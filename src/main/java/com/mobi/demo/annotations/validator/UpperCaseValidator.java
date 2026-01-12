package com.mobi.demo.annotations.validator;

import com.mobi.demo.annotations.UpperCase;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class UpperCaseValidator implements ConstraintValidator<UpperCase,String> {

    private boolean allowNull;
    private boolean trim;

    @Override
    public void initialize(UpperCase constraintAnnotation) {
        this.allowNull = constraintAnnotation.allowNull();
        this.trim = constraintAnnotation.trim();
    }

    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if(s == null) return allowNull;
        String v = trim ? s.trim() : s;
        return v.equals(v.toUpperCase());
    }
}
