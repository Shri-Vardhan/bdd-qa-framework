package com.qa.automation.common;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyMap;

@Component
public class SharedStorage {

    private final ConcurrentHashMap<String, Object> sharedInfo = new ConcurrentHashMap<>();

    public <T> T getSharedInfoItem(String tag, Class<T> valueType) {
        try {
            return valueType.cast(sharedInfo.get(tag));
        } catch (ClassCastException e) {
            return null;
        }
    }

    @SuppressWarnings("rawtypes")
    public <T, U> Map<T, U> getSharedInfoMap(String tag, Class<T> keyType, Class<U> valueType) {
        try {

            Map<T, U> valueMap = new HashMap<>();

            List<Map.Entry> mapEntries = asList(getSharedInfoItem(tag, Map.Entry[].class));
            mapEntries.forEach(
                me -> valueMap.put(keyType.cast(me.getKey()), valueType.cast(me.getValue()))
            );

            return valueMap;

        } catch (ClassCastException e) {
            return emptyMap();
        }
    }

    public <T> void setSharedInfo(String key, T value) {
        sharedInfo.put(key, value);
    }

    public <T> void setSharedInfo(String key, List<T> values) {
        sharedInfo.put(key, values.toArray());
    }

    @SuppressWarnings("rawtypes")
    public <T, U> void setSharedInfo(String key, Map<T, U> valueMap) {
        sharedInfo.put(key, valueMap.entrySet().toArray(new Map.Entry[valueMap.size()]));
    }

    public int getSize() {
        return sharedInfo.size();
    }

    public void cleanUp() {
        sharedInfo.clear();
    }

    public boolean contains(String searchkey) {
        return sharedInfo.containsKey(searchkey);
    }
}
