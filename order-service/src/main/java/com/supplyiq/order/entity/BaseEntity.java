package com.supplyiq.order.entity;

import java.time.Instant;
import lombok.Getter;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.Version;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

// abstract bnane se koi iska new se object nhi bna skta
// is class ka main purpose hai ki jo hmari multiple
// entity classes ke base feilds jo sbme repeat hoge wo baar
// baar na likhna pde ek jgh likh dege and baki 
// sb classes ise extends kr legi to kbhi bhi kuch bhi inme bdlna hua 
// to ek jgh hi bdl lege baar baar bdlna nhi pdega
// 
@Getter
@MappedSuperclass //means isko sirf child class db mn save kr payegi
public abstract class BaseEntity {

    // generation type mainly 2 use hote hn 
    // ya to IDENTITY ya SEQUENCE
    // IDENTITY -> db ka khud ka auto increment isko id row insert hone ke baad milti hai
    // SEQUENCE -> db ka ek alg counter id hibernate insert se phle le leta hai
    // ab agr IDENTITY lete to hr row alg se insert krni pdti pr
    // SEQUENCE mein hibernate 100 orders ek sath daal payega
    // POSTGRES pe prod mn SEQUENCE hi standard hai
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @CreationTimestamp
    @Column(nullable=false, updatable=false)
    private Instant createdAt;


    @UpdateTimestamp
    @Column(nullable=false)
    private Instant updatedAt;

    // @Version - Optimistic locking
    // ek time pe 2 threads update nhi kr payegi
    // dono ke paas same version hoga same time pe
    // agr ek ne update kr diya version update 
    // dusri old version number se update krne jayegi hibernate error de dega
    @Version
    private Long version;
}
