package dev.den15.banking.domain.transaction.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Recipient {

    @Column(name = "recipient_first_name", length = 100)
    private String firstName;

    @Column(name = "recipient_middle_name", length = 100)
    private String middleName;

    @Column(name = "recipient_last_name", length = 100)
    private String lastName;


    protected Recipient() {
    }


    public Recipient(
            String firstName,
            String middleName,
            String lastName
    ) {
        this.firstName = firstName;
        this.middleName = middleName;
        this.lastName = lastName;
    }


    public String getFullName() {
        StringBuilder fullName = new StringBuilder(firstName);

        if (middleName != null && !middleName.isBlank()) {
            fullName.append(" ").append(middleName);
        }

        fullName.append(" ").append(lastName);

        return fullName.toString();
    }


    public String getMaskedName() {
        StringBuilder maskedName = new StringBuilder(firstName);

        if (middleName != null && !middleName.isBlank()) {
            maskedName.append(" ").append(middleName);
        }

        maskedName.append(" ")
                .append(lastName.charAt(0))
                .append(".");

        return maskedName.toString();
    }
}