package com.example.lostfound.common;

public interface ErrorCode {
    int SUCCESS = 200, BAD_REQUEST = 400, UNAUTHORIZED = 401, FORBIDDEN = 403, NOT_FOUND = 404, BUSINESS_ERROR = 409,
            SERVER_ERROR = 500;
}
