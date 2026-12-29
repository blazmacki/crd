package com.example.CarRental.app;

import com.example.CarRental.domain.CarType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "inventory")
@Getter
@Setter
@NoArgsConstructor
public class InventoryEntity {
    @Id
    @Enumerated(EnumType.STRING)
    CarType carType;
    int capacity;
}
