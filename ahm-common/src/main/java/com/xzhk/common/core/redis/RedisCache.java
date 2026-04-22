package com.xzhk.common.core.redis;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 本地内存缓存（替代 Redis，单机部署专用）
 * 保持与原 RedisCache 相同的 API，无需修改调用方代码。
 */
@Component
public class RedisCache {
    /**
     * 缓存条目：value + 过期时间戳（-1 表示永不过期）
     */
    private static class Entry {
        final Object value;
        final long expireAt; // System.currentTimeMillis()，-1 = 永不过期

        Entry(Object value, long expireAt) {
            this.value = value;
            this.expireAt = expireAt;
        }

        boolean isExpired() {
            return expireAt != -1 && System.currentTimeMillis() > expireAt;
        }
    }

    private final ConcurrentHashMap<String, Entry> store = new ConcurrentHashMap<>(256);

    // ==================== 基础操作 ====================

    public <T> void setCacheObject(String key, T value) {
        store.put(key, new Entry(value, -1));
    }

    public <T> void setCacheObject(String key, T value, long timeout, TimeUnit timeUnit) {
        long expireAt = timeout <= 0 ? -1 : System.currentTimeMillis() + timeUnit.toMillis(timeout);
        store.put(key, new Entry(value, expireAt));
    }

    public boolean expire(String key, long timeout, TimeUnit unit) {
        Entry e = store.get(key);
        if (e == null || e.isExpired()) return false;
        long expireAt = timeout <= 0 ? -1 : System.currentTimeMillis() + unit.toMillis(timeout);
        store.put(key, new Entry(e.value, expireAt));
        return true;
    }

    public long getExpire(String key) {
        Entry e = store.get(key);
        if (e == null || e.isExpired()) return -2;
        if (e.expireAt == -1) return -1;
        return Math.max(0, (e.expireAt - System.currentTimeMillis()) / 1000);
    }

    public boolean hasKey(String key) {
        Entry e = store.get(key);
        if (e == null) return false;
        if (e.isExpired()) {
            store.remove(key);
            return false;
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    public <T> T getCacheObject(String key) {
        Entry e = store.get(key);
        if (e == null) return null;
        if (e.isExpired()) {
            store.remove(key);
            return null;
        }
        return (T) e.value;
    }

    public boolean deleteObject(String key) {
        return store.remove(key) != null;
    }

    public long deleteObject(Collection<String> keys) {
        if (keys == null) return 0;
        long count = 0;
        for (String key : keys) {
            if (store.remove(key) != null) count++;
        }
        return count;
    }

    // ==================== Set ====================

    public <T> long setCacheSet(String key, Set<T> dataSet) {
        store.put(key, new Entry(new HashSet<>(dataSet), -1));
        return dataSet.size();
    }

    @SuppressWarnings("unchecked")
    public <T> Set<T> getCacheSet(String key) {
        Entry e = store.get(key);
        if (e == null || e.isExpired()) return new HashSet<>();
        return (Set<T>) e.value;
    }

    // ==================== List ====================

    public <T> long setCacheList(String key, List<T> dataList) {
        store.put(key, new Entry(new ArrayList<>(dataList), -1));
        return dataList.size();
    }

    @SuppressWarnings("unchecked")
    public <T> List<T> getCacheList(String key) {
        Entry e = store.get(key);
        if (e == null || e.isExpired()) return new ArrayList<>();
        return (List<T>) e.value;
    }

    // ==================== Map ====================

    public <T> void setCacheMap(String key, Map<String, T> dataMap) {
        store.put(key, new Entry(new HashMap<>(dataMap), -1));
    }

    @SuppressWarnings("unchecked")
    public <T> Map<String, T> getCacheMap(String key) {
        Entry e = store.get(key);
        if (e == null || e.isExpired()) return new HashMap<>();
        return (Map<String, T>) e.value;
    }

    public <T> void setCacheMapValue(String key, String hKey, T value) {
        @SuppressWarnings("unchecked")
        Map<String, T> map = (Map<String, T>) getCacheMap(key);
        if (map == null) map = new HashMap<>();
        map.put(hKey, value);
        setCacheMap(key, map);
    }

    public <T> T getCacheMapValue(String key, String hKey) {
        Map<String, T> map = getCacheMap(key);
        return map == null ? null : map.get(hKey);
    }

    public <T> List<T> getMultiCacheMapValue(String key, Collection<Object> hKeys) {
        Map<String, T> map = getCacheMap(key);
        List<T> result = new ArrayList<>();
        if (map != null) {
            for (Object hKey : hKeys) {
                T v = map.get(String.valueOf(hKey));
                if (v != null) result.add(v);
            }
        }
        return result;
    }

    // ==================== Keys（支持 prefix* 通配） ====================

    public Collection<String> keys(String pattern) {
        // 清理过期 key
        store.entrySet().removeIf(en -> en.getValue().isExpired());
        if (pattern == null || pattern.isEmpty()) return store.keySet();
        if (pattern.endsWith("*")) {
            String prefix = pattern.substring(0, pattern.length() - 1);
            List<String> result = new ArrayList<>();
            for (String k : store.keySet()) {
                if (k.startsWith(prefix)) result.add(k);
            }
            return result;
        }
        return store.containsKey(pattern) ? Collections.singletonList(pattern) : Collections.emptyList();
    }

    /**
     * 返回当前缓存条目数（用于监控页面）
     */
    public long size() {
        store.entrySet().removeIf(en -> en.getValue().isExpired());
        return store.size();
    }
}
