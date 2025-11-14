package com.mobi.demo.util;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class LetterCounter {
    public static String countLettersAsString(String input)
    {
        if(input.isEmpty() || input == null) return "";
        Map<String,Integer> count =  new LinkedHashMap<>();
        String fixedInput = input.toLowerCase().trim();
        String[] split =  fixedInput.split("");
        if(split.length>0)
        {
            for (String s: split) {
              if(!s.equals(" "))
              {
                  count.put(s,count.getOrDefault(s,0)+1);
              }
            }
            String output = count.entrySet().stream().map(entry->entry.getKey()+":"+"*".repeat(entry.getValue())).collect(Collectors.joining(","));
            return output;
        }
        return null;
    }
}
