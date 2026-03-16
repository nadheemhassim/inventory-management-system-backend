package com.example.ims.entity;


import jakarta.persistence.*;

@Entity
public class BankDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String accountName;
    private String accountNumber;
    private String bankName;

    @Column(length = 1000)
    private String bankAddress;

    private String beneficiaryAddress;
    private String swiftBic;
    private String sortCode;
    private String branchCode;
    private String countryRegion;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAccountName() {
        return accountName;
    }

    public String getBankAddress() {
        return bankAddress;
    }

    public String getBankName() {
        return bankName;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getBeneficiaryAddress() {
        return beneficiaryAddress;
    }

    public String getBranchCode() {
        return branchCode;
    }

    public String getCountryRegion() {
        return countryRegion;
    }

    public String getSortCode() {
        return sortCode;
    }

    public String getSwiftBic() {
        return swiftBic;
    }

    public void setBankAddress(String bankAddress) {
        this.bankAddress = bankAddress;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public void setBeneficiaryAddress(String beneficiaryAddress) {
        this.beneficiaryAddress = beneficiaryAddress;
    }


    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }

    public void setCountryRegion(String countryRegion) {
        this.countryRegion = countryRegion;
    }

    public void setSortCode(String sortCode) {
        this.sortCode = sortCode;
    }

    public void setSwiftBic(String swiftBic) {
        this.swiftBic = swiftBic;
    }


}