
package com.splitcart.product.model;


import lombok.*;

/*
Agregar las anotaciones de lombok para getters, setters y constructores
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Availability {

  private String sku;
  private int available;
}
