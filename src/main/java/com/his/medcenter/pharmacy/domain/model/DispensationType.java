package com.his.medcenter.pharmacy.domain.model;

/**
 * Defines who is financially responsible for a medication dispensation.
 */
public enum DispensationType {

    /**
     * Patient pays the full amount.
     */
    PAID,

    /**
     * Medication is covered by private or public insurance.
     */
    INSURANCE,

    /**
     * Medication is provided at no cost by the hospital.
     */
    HOSPITAL_COVERED,

    /**
     * Medication is funded by a government healthcare program.
     */
    GOVERNMENT_PROGRAM,

    /**
     * Medication is provided free of charge through a donation program.
     */
    DONATION,

    /**
     * Medication is partially paid by the patient and partially covered
     * by another funding source.
     */
    PARTIALLY_COVERED,

    /**
     * Medication is provided without any financial charge.
     */
    FREE
}