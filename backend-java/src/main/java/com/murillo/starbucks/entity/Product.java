package com.murillo.starbucks.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Mapeia a tabela "products". Equivale à classe Product do models.py.
 *
 * De propósito, NÃO existe aqui uma lista de pedidos (o "orders = relationship(...)" do Python):
 * nenhuma rota precisa navegar de produto para pedidos, e mapear só um lado
 * elimina o risco de recursão infinita (produto -> pedidos -> produto -> ...).
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // a coluna é "serial": quem gera o id é o banco
    private Integer id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    // BigDecimal guarda valores monetários sem erro de arredondamento (ao contrário de double).
    @Column(name = "price_small", nullable = false, precision = 18, scale = 2)
    private BigDecimal priceSmall;

    @Column(name = "price_medium", nullable = false, precision = 20, scale = 2)
    private BigDecimal priceMedium;

    @Column(name = "price_large", nullable = false, precision = 22, scale = 2)
    private BigDecimal priceLarge;

    /** Construtor vazio exigido pelo JPA para montar o objeto a partir do banco. */
    protected Product() {
    }

    public Product(String name, BigDecimal priceSmall, BigDecimal priceMedium, BigDecimal priceLarge) {
        this.name = name;
        this.priceSmall = priceSmall;
        this.priceMedium = priceMedium;
        this.priceLarge = priceLarge;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPriceSmall() {
        return priceSmall;
    }

    public BigDecimal getPriceMedium() {
        return priceMedium;
    }

    public BigDecimal getPriceLarge() {
        return priceLarge;
    }
}
