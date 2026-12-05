package com.plag.cards;

import java.io.Serializable;

/** A single loyalty card saved on this device. */
public class Card implements Serializable {
    public String id;
    public String name;
    public String code;
    public String format;
    public String image = "";
    public String preset = "auto";

    public Card(String id, String name, String code, String format) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.format = format;
    }
}
