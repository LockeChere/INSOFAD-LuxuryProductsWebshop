package com.luxuryproductsholding.api.models;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Model klasse die een bestelling in het systeem vertegenwoordigt
 * Bevat alle informatie over een bestelling inclusief items, status en retour informatie
 */
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue
    private long id;

    /**
     * De gebruiker die de bestelling heeft geplaatst
     */
    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @JsonManagedReference
    private CustomUser user;

    /**
     * De items die in de bestelling zitten
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<OrderItem> orderItems;

    /**
     * Foto's die bij de retour aanvraag zijn geüpload
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ReturnPhoto> returnPhotos;

    private String shippingAddress;
    private BigDecimal totalPrice;
    private LocalDateTime orderDate;
    private String returnReason;

    /**
     * De status van de retour aanvraag
     * PENDING: Retour aanvraag is ingediend maar nog niet verwerkt
     * APPROVED: Retour is goedgekeurd
     * REJECTED: Retour is afgewezen
     * COMPLETED: Retour proces is afgerond
     */
    @Enumerated(EnumType.STRING)
    private ReturnStatus returnStatus;

    /**
     * De status van de bestelling
     * PENDING: Bestelling is geplaatst maar nog niet verwerkt
     * PROCESSING: Bestelling wordt verwerkt
     * SHIPPED: Bestelling is verzonden
     * DELIVERED: Bestelling is afgeleverd
     * CANCELLED: Bestelling is geannuleerd
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @JsonProperty("status")
    private OrderStatus status = OrderStatus.PENDING;

    public enum ReturnStatus {
        PENDING,    // Retour aanvraag is ingediend
        APPROVED,   // Retour is goedgekeurd
        REJECTED,   // Retour is afgewezen
        COMPLETED   // Retour proces is afgerond
    }

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    public enum OrderStatus {
        PENDING,     // Bestelling is geplaatst
        PROCESSING,  // Bestelling wordt verwerkt
        SHIPPED,     // Bestelling is verzonden
        DELIVERED,   // Bestelling is afgeleverd
        CANCELLED;   // Bestelling is geannuleerd

        @Override
        public String toString() {
            return this.name();
        }
    }

    @ManyToOne
    @JoinColumn(name = "promocode_id")
    private Promocode promocode;


    /**
     * Maakt een nieuwe bestelling aan met de huidige datum
     */
    public Order() {
        this.orderDate = LocalDateTime.now();
    }

    /**
     * Maakt een nieuwe bestelling aan met opgegeven adres en totaalprijs
     * @param shippingAddress Afleveradres
     * @param totalPrice Totaalprijs van de bestelling
     */
    public Order(String shippingAddress, BigDecimal totalPrice) {
        this.shippingAddress = shippingAddress;
        this.totalPrice = totalPrice;
    }

    public long getId() {
        return id;
    }

    public CustomUser getUser() {
        return user;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public String getReturnReason() {
        return returnReason;
    }

    public ReturnStatus getReturnStatus() {
        return returnStatus;
    }

    @JsonProperty("status")
    public OrderStatus getStatus() {
        return status;
    }

    public List<ReturnPhoto> getReturnPhotos() {
        return returnPhotos;
    }

    public Promocode getPromocode() {
        return promocode;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUser(CustomUser user) {
        this.user = user;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }

    public void setReturnStatus(ReturnStatus returnStatus) {
        this.returnStatus = returnStatus;
    }

    @JsonProperty("status")
    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public void setReturnPhotos(List<ReturnPhoto> returnPhotos) {
        this.returnPhotos = returnPhotos;
    }

    public void setPromocode(Promocode promocode) {
        this.promocode = promocode;
    }

}
