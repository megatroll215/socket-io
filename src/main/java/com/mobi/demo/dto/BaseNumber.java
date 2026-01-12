package com.mobi.demo.dto;

import lombok.*;

@Getter@Setter@Builder
@NoArgsConstructor@AllArgsConstructor
public class BaseNumber <T extends Number>{
    private T value;

    public T getValue() {return value; }

    public void setValue(T value) {this.value = value; }

    @Override
    public String toString() {
        return value.toString();
    }
}
