package com.comeon.assignment.realitycheck.model;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "Player profile and account metadata returned by the reality check API.")
public class PlayerRecord {

    @Schema(description = "Player identifier.", example = "1001")
    public long id;

    @Schema(description = "Franchise identifier.", example = "10")
    public long franchiseId;

    @Schema(description = "Player username.", example = "erik.andersson")
    public String username;

    @Schema(description = "Player email address.", example = "erik.andersson@example.com")
    public String email;

    @Schema(description = "Player first name.", example = "Erik")
    public String firstName;

    @Schema(description = "Player last name.", example = "Andersson")
    public String lastName;

    @Schema(description = "Player gender.", example = "M")
    public String gender;

    @Schema(description = "Player date of birth.", example = "1988-04-12")
    public LocalDate birthDate;

    @Schema(description = "Player country code.", example = "SE")
    public String country;

    @Schema(description = "Player city.", example = "Stockholm")
    public String city;

    @Schema(description = "Player street address.", example = "Kungsgatan 1")
    public String address;

    @Schema(description = "Player postal code.", example = "11143")
    public String postalCode;

    @Schema(description = "Player phone number.", example = "+46701234567")
    public String phone;

    @Schema(description = "Player currency code.", example = "SEK")
    public String currency;

    @Schema(description = "Player display language.", example = "sv")
    public String language;

    @Schema(description = "Player time zone used for formatting timestamps.", example = "Europe/Stockholm")
    public String timezone;

    @Schema(description = "ISO-8601 registration timestamp.", example = "2021-02-01T10:00:00Z")
    public String registeredAt;

    @Schema(description = "ISO-8601 timestamp of the last login.", example = "2026-07-01T08:30:00Z")
    public String lastLoginAt;

    @Schema(description = "Know your customer status.", example = "VERIFIED")
    public String kycStatus;

    @Schema(description = "VIP level of the player.", example = "3")
    public int vipLevel;

    @Schema(description = "Whether the player opted into marketing.", example = "true")
    public boolean marketingOptIn;

    @Schema(description = "Whether the player is self-excluded.", example = "false")
    public boolean selfExcluded;

    @Schema(description = "Deposit limit in minor currency units.", example = "500000")
    public long depositLimitMinor;

    @Schema(description = "Current balance in minor currency units.", example = "125000")
    public long balanceMinor;

    @Schema(description = "Bonus balance in minor currency units.", example = "5000")
    public long bonusBalanceMinor;

    @Schema(description = "Loyalty points balance.", example = "8400")
    public long loyaltyPoints;

    @Schema(description = "Affiliate ID for player referral tracking.", example = "AFF-42")
    public String affiliateId;

    @Schema(description = "Referral code assigned to the player.", example = "ERIK2021")
    public String referralCode;

    @Schema(description = "Player risk score.", example = "17")
    public int riskScore;

    @Schema(description = "Current account status.", example = "ACTIVE")
    public String accountStatus;

    @Schema(description = "ISO-8601 creation timestamp.", example = "2021-02-01T10:00:00Z")
    public String createdAt;

    @Schema(description = "ISO-8601 last updated timestamp.", example = "2026-07-01T08:30:00Z")
    public String updatedAt;
}
