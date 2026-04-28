package org.htzh.common.jetlinks.iot.controll;

import org.htzh.common.jetlinks.common.BaseController;
import org.htzh.common.jetlinks.common.BaseService;
import org.htzh.common.jetlinks.iot.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/iot/product")
public class ProductController extends BaseController<Void> {

    @Autowired
    private ProductService productService;

    @Override
    protected BaseService getService() {
        return productService;
    }
}