package br.com.mock.spdata.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "spdata")
public class SpdataProperties {

    public enum SimulationMode {
        SUCCESS, VALIDATION_ERROR, DUPLICATE_EXAM, INVALID_PASSWORD, MISSING_RESULT, INVALID_EXAM_CODE
    }

    private String expectedPassword = "123456789725d2f64ee57c3972eb42e07f99d06c";
    private String expectedCnpj = "46193530000102";
    private boolean validateHash = false;
    private boolean validateSignature = false;
    private SimulationMode mode = SimulationMode.SUCCESS;
    private boolean strictCnpj = false;

    public String getExpectedPassword() { return expectedPassword; }
    public void setExpectedPassword(String expectedPassword) { this.expectedPassword = expectedPassword; }
    public String getExpectedCnpj() { return expectedCnpj; }
    public void setExpectedCnpj(String expectedCnpj) { this.expectedCnpj = expectedCnpj; }
    public boolean isValidateHash() { return validateHash; }
    public void setValidateHash(boolean validateHash) { this.validateHash = validateHash; }
    public boolean isValidateSignature() { return validateSignature; }
    public void setValidateSignature(boolean validateSignature) { this.validateSignature = validateSignature; }
    public SimulationMode getMode() { return mode; }
    public void setMode(SimulationMode mode) { this.mode = mode; }
    public boolean isStrictCnpj() { return strictCnpj; }
    public void setStrictCnpj(boolean strictCnpj) { this.strictCnpj = strictCnpj; }
}
