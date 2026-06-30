package org.mycompany.something_service.service;

import org.mycompany.something_service.dto.request.CategoryReq;
import org.mycompany.something_service.dto.response.CategoryRes;

import java.util.List;

public interface ICategotyService {
    public void create(CategoryReq category);
    public void update(Long id,CategoryReq category);
    public void delete(Long id);
    public List<CategoryRes> index();
}
