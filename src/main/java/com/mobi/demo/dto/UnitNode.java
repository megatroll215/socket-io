package com.mobi.demo.dto;

import java.util.ArrayList;
import java.util.List;

public class UnitNode {
    private String code;
    private String name;
    private String oldcode;
    private String pcode;
    private String id;
    private String pid;

    private List<UnitNode> children = new ArrayList<>();

    public UnitNode() {}

    public UnitNode(UnitDto dto) {
        this.code = dto.getCode();
        this.name = dto.getName();
        this.oldcode = dto.getOldcode();
        this.pcode = dto.getPcode();
        this.id = dto.getId();
        this.pid = dto.getPid();
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getOldcode() { return oldcode; }
    public void setOldcode(String oldcode) { this.oldcode = oldcode; }

    public String getPcode() { return pcode; }
    public void setPcode(String pcode) { this.pcode = pcode; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPid() { return pid; }
    public void setPid(String pid) { this.pid = pid; }

    public List<UnitNode> getChildren() { return children; }
    public void setChildren(List<UnitNode> children) { this.children = children; }
}