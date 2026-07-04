package com.xxxy.zjx.service;

import java.util.List;

public interface BaseService<T> {
    public int add(T t);
    public int update(T t);
    public int delete(T t);
    public List<T> getAll(T t);
    public T getModelByName(String name);
    public T getModelById(Integer id);
    public List<T> getAllByPage(T t,int pageNo,int pageSize);
    public boolean isExist(String name);


}
