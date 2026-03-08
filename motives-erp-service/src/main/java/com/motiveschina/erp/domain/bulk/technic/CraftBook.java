package com.motiveschina.erp.domain.bulk.technic;

import com.google.common.collect.Lists;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.util.List;

@Entity
@Table(name = "craft_book")
@Getter
@Setter
@FieldNameConstants
@Deprecated
public class CraftBook {

    @Id
    @Column(name = "id", unique = true, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //页名称
    @Column(name = "sheet_name")
    private String sheetName;

    @Enumerated(EnumType.STRING)
    @Column(name = "content_type", length = 20)
    private CraftBookContentType contentType;

    //文本内容json
    @Column(name = "text_content", columnDefinition = "JSON")
    @Type(JsonType.class)
    private List<String> textContent = Lists.newArrayList();

    //图片内容 Text
    @Column(name = "image_content", columnDefinition = "LONGTEXT")
    private String imageContent;

    //翻译后文本 json
    @Column(name = "translated_text_content", columnDefinition = "JSON")
    @Type(JsonType.class)
    private List<String> translatedTextContent = Lists.newArrayList();

    //翻译后图片 json
    @Column(name = "translated_image_content", columnDefinition = "JSON")
    @Type(JsonType.class)
    private List<String> translatedImageContent = Lists.newArrayList();

    //状态 未完成 已完成
    @Column(name = "status")
    private Boolean status;

}
