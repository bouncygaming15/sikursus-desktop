/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

/**
 *
 * @author USER
 */
public class ItemPilihan {
       private final int id;
    private final String label;

    public ItemPilihan(int id, String label) {
        this.id = id;
        this.label = label;
    }

    public int getId() { return id; }

    @Override
    public String toString() { return label; }
}
