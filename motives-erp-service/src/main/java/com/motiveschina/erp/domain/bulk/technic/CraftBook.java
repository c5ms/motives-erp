package com.motiveschina.erp.domain.bulk.technic;

import com.google.common.collect.Lists;
import com.motiveschina.erp.framework.core.jpa.StringListConverter;
import com.motiveschina.erp.framework.utils.ExcelSheetContent;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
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
    @Column(name = "text_content",columnDefinition = "JSON")
    @Convert(converter = StringListConverter.class)
    private List<String> textContent = Lists.newArrayList();

    //图片内容 Text
    @Column(name = "image_content",columnDefinition = "LONGTEXT")
    private String imageContent;

    //翻译后文本 json
    @Column(name = "translated_text_content",columnDefinition = "JSON")
    @Convert(converter = StringListConverter.class)
    private List<String> translatedTextContent = Lists.newArrayList();

    //翻译后图片 json
    @Column(name = "translated_image_content",columnDefinition = "JSON")
    @Convert(converter = StringListConverter.class)
    private List<String> translatedImageContent = Lists.newArrayList();

    //状态 未完成 已完成
    @Column(name = "status")
    private Boolean status;

}
