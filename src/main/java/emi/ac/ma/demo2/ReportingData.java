package emi.ac.ma.demo2;

import java.io.Serializable;

public record ReportingData(BillingData billingData, double billingTotal) {
}
