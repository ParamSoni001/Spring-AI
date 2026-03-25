package com.example.SpringAI.DTO;

import java.util.List;

public record Countries(List<String> countries) {
}

/*
public class Countries{

    private final List<String> countries;

    public Countries(List<String> countries){
        this.countries=countries;
    }

    public String getCountries(){
        return countries;
    }

    // equals(), hashCode(),

}
*/