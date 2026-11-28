package com.murillo.starbucks.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.LocalDateTime;

/**
 * Mapeia a tabela "orders". Equivale à classe Order do models.py.
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "customer_name", nullable = false, length = 50)
    private String customerName;

    /*
     * Muitos pedidos -> um produto (a FK product_id).
     * - LAZY: o produto só é buscado no banco se alguém realmente usar seus dados.
     * - Sem "cascade": apagar ou salvar um pedido NUNCA deve apagar ou alterar o produto.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "size", nullable = false, length = 20)
    private String size;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    /*
     * O valor vem do "default now()" do banco, igual ao server_default=func.now() do Python.
     * insertable/updatable = false: o Java não envia essa coluna no INSERT.
     * @Generated: depois do INSERT, o Hibernate lê o valor que o banco gerou
     * (o papel do db.refresh(new_order) no Python).
     */
    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Construtor vazio exigido pelo JPA. */
    protected Order() {
    }

    public Order(String customerName, Product product, String size, Integer quantity) {
        this.customerName = customerName;
        this.product = product;
        this.size = size;
        this.quantity = quantity;
    }

    public Integer getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Product getProduct() {
        return product;
    }

    public String getSize() {
        return size;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
