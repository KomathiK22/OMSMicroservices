package com.springai.order.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderID;
    private  Long lineID;
    private Long itemID;
    private Long quanity;
    
	public Order(Long orderID, Long lineID, Long itemID, Long quanity) {
		super();
		this.orderID = orderID;
		this.lineID = lineID;
		this.itemID = itemID;
		this.quanity = quanity;
	}
	public Long getOrderID() {
		return orderID;
	}
	public void setOrderID(Long orderID) {
		this.orderID = orderID;
	}
	public Long getLineID() {
		return lineID;
	}
	public void setLineID(Long lineID) {
		this.lineID = lineID;
	}
	public Long getItemID() {
		return itemID;
	}
	public void setItemID(Long itemID) {
		this.itemID = itemID;
	}
	public Long getQuanity() {
		return quanity;
	}
	public void setQuanity(Long quanity) {
		this.quanity = quanity;
	}
	@Override
	public String toString() {
		return "Order [" + (orderID != null ? "orderID=" + orderID + ", " : "")
				+ (lineID != null ? "lineID=" + lineID + ", " : "") + (itemID != null ? "itemID=" + itemID + ", " : "")
				+ (quanity != null ? "quanity=" + quanity : "") + "]";
	}

   
}

