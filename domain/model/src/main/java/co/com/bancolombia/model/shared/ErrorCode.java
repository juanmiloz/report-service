package co.com.bancolombia.model.shared;

public interface ErrorCode {
    String getAppCode();
    int getHttpCode();
    String getMessage();
}
