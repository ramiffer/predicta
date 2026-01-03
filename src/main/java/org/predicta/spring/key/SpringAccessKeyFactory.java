package org.predicta.spring.key;

import org.predicta.core.key.AccessKey;
import org.predicta.core.key.QueryKey;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

@Component
public class SpringAccessKeyFactory {

    public AccessKey from(Method method, Object[] args) {
        return new QueryKey(method.getDeclaringClass(), method.getName(), Arrays.asList(args));
    }
}