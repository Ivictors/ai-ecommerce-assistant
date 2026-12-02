package com.victor.ecommerce.application.research;

public interface SearchRateLimiter {

    boolean tryAcquire();
}
