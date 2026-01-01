package co.com.bancolombia.dynamodb.dao;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

@DynamoDbBean
public class ApprovedReport {

    private String metric;
    private String value;

    public ApprovedReport() {
    }

    public ApprovedReport(String metric, String value) {
        this.metric = metric;
        this.value = value;
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("metric")
    public String getMetric() {
        return metric;
    }

    public void setMetric(String metric) {
        this.metric = metric;
    }

    @DynamoDbAttribute("value")
    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
