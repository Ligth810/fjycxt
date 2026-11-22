package com.fjycxt.prize.mq.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddPrizeOrderMessage implements Serializable {

    private  static final long serialVersionUID = 1L;

    private Long prizeId;

    private Long userId;

    private Integer price;
}