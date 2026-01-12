package com.mobi.demo.dto;

import com.mobi.demo.annotations.UpperCase;
import lombok.Data;

@Data
public class Machine {
    private String id;
    private String name;
    @UpperCase(message = "Mã máy phải ở dạng UpperCase")
    private String machineCode;
}
