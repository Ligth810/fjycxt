package com.fjycxt.article.mq.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleLikeMessage implements Serializable {

    private  static final long serialVersionUID = 1L;

    private Long articleId;

    private String userId;

    private Long newCount;
}