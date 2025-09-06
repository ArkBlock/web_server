package net.bit41.apiserver.exception;

public class ApiS3Exception extends ApiException {

    public ApiS3Exception() {
        super("The internal S3 error is occurred.");
    }
}
