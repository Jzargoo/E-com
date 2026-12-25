package com.jzargo.inventory.entity;

public enum InventoryStatus{
    POPULATED, // when q > 0
    DEPLETED, // when q = 0
}
