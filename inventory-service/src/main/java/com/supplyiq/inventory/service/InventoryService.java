package com.supplyiq.inventory.service;

import com.supplyiq.inventory.dto.CreateInventoryItemRequest;
import com.supplyiq.inventory.dto.InventoryItemResponse;
import com.supplyiq.inventory.dto.ReservationResponse;
import com.supplyiq.inventory.dto.ReserveItemRequest;
import com.supplyiq.inventory.dto.ReserveStockRequest;
import com.supplyiq.inventory.dto.ReservedItemResponse;
import com.supplyiq.inventory.entity.InventoryItem;
import com.supplyiq.inventory.entity.ReservationStatus;
import com.supplyiq.inventory.entity.StockReservation;
import com.supplyiq.inventory.exception.InventoryItemNotFoundException;
import com.supplyiq.inventory.exception.ReservationNotFoundException;
import com.supplyiq.inventory.repository.InventoryItemRepository;
import com.supplyiq.inventory.repository.StockReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private final InventoryItemRepository itemRepository;
    private final StockReservationRepository reservationRepository;

    public InventoryService(InventoryItemRepository itemRepository,
                            StockReservationRepository reservationRepository) {
        this.itemRepository = itemRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional(readOnly = true)
    public InventoryItemResponse getItem(String sku) {
        return toResponse(itemRepository.findBySku(sku)
                .orElseThrow(() -> new InventoryItemNotFoundException(sku)));
    }

    @Transactional(readOnly = true)
    public List<InventoryItemResponse> getAllItems() {
        return itemRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public InventoryItemResponse createItem(CreateInventoryItemRequest request) {
        InventoryItem item = new InventoryItem(request.sku(), request.name(),
                request.unitPrice(), request.availableQuantity());
        // saveAndFlush so a duplicate SKU fails here (unique constraint -> 409), not at commit.
        return toResponse(itemRepository.saveAndFlush(item));
    }

    // Reserve all items of an order, all-or-nothing.
    @Transactional
    public ReservationResponse reserve(ReserveStockRequest request) {
        Long orderId = request.orderId();

        // 1. Idempotency: order-service may retry the same request (timeout, Feign retry).
        //    If this order already has reservations, return them instead of reserving twice.
        List<StockReservation> existing = reservationRepository.findByOrderIdOrderBySku(orderId);
        if (!existing.isEmpty()) {
            log.info("Reservation already exists orderId={}, returning existing", orderId);
            return toReservationResponse(orderId, existing);
        }

        // 2. Same SKU sent twice in one request -> add quantities. TreeMap keeps SKUs sorted.
        Map<String, Integer> quantityBySku = new TreeMap<>();
        for (ReserveItemRequest item : request.items()) {
            quantityBySku.merge(item.sku(), item.quantity(), Integer::sum);
        }

        // 3. Lock all rows (sorted by SKU -> no deadlocks). Concurrent reservations for these SKUs wait here.
        Map<String, InventoryItem> itemsBySku = itemRepository.findAllBySkuForUpdate(quantityBySku.keySet())
                .stream()
                .collect(Collectors.toMap(InventoryItem::getSku, Function.identity()));

        // 4. Check + reserve. Any failure throws -> whole transaction rolls back -> nothing reserved.
        List<StockReservation> reservations = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : quantityBySku.entrySet()) {
            InventoryItem item = itemsBySku.get(entry.getKey());
            if (item == null) {
                throw new InventoryItemNotFoundException(entry.getKey());
            }
            item.reserve(entry.getValue());
            reservations.add(new StockReservation(orderId, item.getSku(), entry.getValue(), item.getUnitPrice()));
        }

        // saveAllAndFlush: a racing duplicate request for the same order hits the unique constraint here -> 409.
        List<StockReservation> saved = reservationRepository.saveAllAndFlush(reservations);
        log.info("Stock reserved orderId={} items={}", orderId, quantityBySku);
        return toReservationResponse(orderId, saved);
    }

    // Give reserved stock back (order cancelled / failed). Calling it twice is safe.
    @Transactional
    public ReservationResponse release(Long orderId) {
        List<StockReservation> reservations = reservationRepository.findByOrderIdOrderBySku(orderId);
        if (reservations.isEmpty()) {
            throw new ReservationNotFoundException(orderId);
        }

        List<StockReservation> active = reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.RESERVED)
                .toList();
        if (active.isEmpty()) {
            return toReservationResponse(orderId, reservations);   // already released
        }

        Map<String, InventoryItem> itemsBySku = itemRepository
                .findAllBySkuForUpdate(active.stream().map(StockReservation::getSku).toList())
                .stream()
                .collect(Collectors.toMap(InventoryItem::getSku, Function.identity()));

        for (StockReservation reservation : active) {
            itemsBySku.get(reservation.getSku()).release(reservation.getQuantity());
            reservation.markReleased();
        }

        log.info("Stock released orderId={}", orderId);
        return toReservationResponse(orderId, reservations);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservation(Long orderId) {
        List<StockReservation> reservations = reservationRepository.findByOrderIdOrderBySku(orderId);
        if (reservations.isEmpty()) {
            throw new ReservationNotFoundException(orderId);
        }
        return toReservationResponse(orderId, reservations);
    }

    private InventoryItemResponse toResponse(InventoryItem item) {
        return new InventoryItemResponse(item.getSku(), item.getName(), item.getUnitPrice(),
                item.getAvailableQuantity(), item.getReservedQuantity());
    }

    private ReservationResponse toReservationResponse(Long orderId, List<StockReservation> reservations) {
        List<ReservedItemResponse> items = reservations.stream()
                .map(r -> new ReservedItemResponse(r.getSku(), r.getQuantity(), r.getUnitPrice()))
                .toList();
        // All rows of one order always share a status (reserved together, released together).
        return new ReservationResponse(orderId, reservations.get(0).getStatus(), items);
    }
}
