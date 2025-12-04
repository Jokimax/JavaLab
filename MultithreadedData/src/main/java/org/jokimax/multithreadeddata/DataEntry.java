package org.jokimax.multithreadeddata;

import java.time.LocalDate;

public record DataEntry(Integer id, String name, String surname, String email, String gender, String country, String domain, LocalDate birthdate) { }
