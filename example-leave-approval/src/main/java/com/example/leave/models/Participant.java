package com.example.leave.models;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The two people in this simulation and the reporting relationship between them. */
@Getter
@RequiredArgsConstructor
public enum Participant {

    MANAGER("Ama Mensah", null),
    EMPLOYEE("Albert Atchurey", MANAGER);

    private final String fullName;
    private final Participant manager;
}
