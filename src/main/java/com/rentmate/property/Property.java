package com.rentmate.property;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;;

@Entity
@Table(name = "properties")
public class Property {
    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private long id;

    private String address;
    private String name;
    private int price;
    private int bedroom;
    private int bathroom;
    private int area;
    private String type;
    private String description;
    private List<String> images;
}
