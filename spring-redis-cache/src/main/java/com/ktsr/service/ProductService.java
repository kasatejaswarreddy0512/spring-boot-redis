package com.ktsr.service;

import com.ktsr.dto.ProductRequest;
import com.ktsr.model.Product;
import com.ktsr.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService  implements Serializable {

    private final ProductRepository productRepository;

    public Product createProduct(ProductRequest productRequest){
        Product product = new Product();

        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setQuantity(productRequest.getQuantity());
        product.setCategory(productRequest.getCategory());
        product.setBrand(productRequest.getBrand());
        product.setAvailable(productRequest.getAvailable());

        return productRepository.save(product);
    }

    /*
     * @Cacheable is used to cache the result of this method in Redis.
     *
     * value = "products"
     * This is the cache name.
     *
     * key = "'all'"
     * This is a fixed cache key because getAllProducts() has no parameter.
     *
     * Redis key will be:
     * products::all
     *
     * First request:
     * - Method will execute
     * - Data will come from MySQL
     * - Result will be stored in Redis
     *
     * Second request:
     * - Method will NOT execute
     * - Data will come directly from Redis
     */
    @Cacheable(value = "products", key = "'all'")
    public List<Product> getAllProducts(){
        simulateSlowDBCall();
        return productRepository.findAll();
    }

    /*
     * @Cacheable is used to store method result in Redis cache.
     *
     * First request:
     * - Data is fetched from MySQL database
     * - Method runs fully
     * - Result is saved in Redis cache
     *
     * Second request with same id:
     * - Data is fetched from Redis cache
     * - Method body is NOT executed
     * - Database call is avoided
     *
     * value = "products"
     * This is the cache name.
     *
     * key = "#id"
     * This means the method parameter id is used as the cache key.
     *
     * Example:
     * If id = 1, Redis key will be:
     * products::1
     */
    @Cacheable(value = "products", key = "#id")
    public Product getProductById(Long id){
        simulateSlowDBCall();
        return productRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Product not Found with Id : " + id));
    }

    /*
     * @CachePut is used when we want to update the database
     * and also update the Redis cache with the latest data.
     *
     * value = "products"
     * This is the cache name. It must be the same cache name used in @Cacheable.
     *
     * key = "#id"
     * This means the product id is used as the Redis cache key.
     *
     * Example:
     * If id = 1, Redis will store/update product data under products::1
     */
    @CachePut(value = "products", key="#id")
    public Product updateProduct(Long id, ProductRequest productRequest) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setQuantity(productRequest.getQuantity());
        product.setCategory(productRequest.getCategory());
        product.setBrand(productRequest.getBrand());
        product.setAvailable(productRequest.getAvailable());

        return productRepository.save(product);
    }

    /*
     * @CacheEvict is used to remove data from Redis cache.
     *
     * When a product is deleted from MySQL, we should also remove
     * the same product from Redis cache.
     *
     * value = "products"
     * This is the cache name.
     *
     * key = "#id"
     * This means the method parameter id is used as the cache key.
     *
     * Example:
     * If id = 1, Redis key will be removed:
     * products::1
     */
    @CacheEvict(value = "products", key = "#id")
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        productRepository.delete(product);
    }

    private void simulateSlowDBCall(){
        try{
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
