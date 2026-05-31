package com.portal.service;

import com.portal.entity.App;
import java.util.List;

public interface AppService {
    List<App> list(String category);
    List<String> listCategories();
}
