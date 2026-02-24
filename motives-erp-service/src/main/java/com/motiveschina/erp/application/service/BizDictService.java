package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BizDictConverter;
import com.motiveschina.erp.application.model.command.BizDictBatchImportCommand;
import com.motiveschina.erp.application.model.dto.BizDictDto;
import com.motiveschina.erp.domain.sys.dictionary.BizDict;
import com.motiveschina.erp.domain.sys.dictionary.BizDictRepository;
import com.motiveschina.erp.domain.sys.dictionary.BizDictStatus;
import com.motiveschina.erp.framework.dict.DictionaryReader;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BizDictService {

    private final BizDictRepository bizDictRepository;
    private final DictionaryReader dictionaryReader;
    private final BizDictConverter bizDictConverter;

    @Transactional(rollbackFor = Exception.class)
    public BizDictDto save(BizDictDto dto) {
        var bizDict = Optional.ofNullable(dto.getId())
            .map(bizDictRepository::require)
            .orElseGet(BizDict::new);

        AssertionUtils.must(bizDictRepository.findByIdNotEqualAndDictionaryAndCode(dto.getId(), dto.getDictionary(), dto.getCode()).isEmpty(), "同一字典下的编码不能重复");

        bizDict.setDictionary(dto.getDictionary());
        bizDict.setCode(dto.getCode());
        bizDict.setLabel(dto.getLabel());
        bizDict.setDescription(dto.getDescription());
        bizDict.setExtension(Optional.ofNullable(dto.getExtension()).orElseGet(HashMap::new));

        bizDictRepository.save(bizDict);
        return bizDictConverter.toDto(bizDict);
    }

    @Transactional(rollbackFor = Exception.class)
    public BizDictDto submit(Long id) {
        var bizDict = bizDictRepository.require(id);
        bizDict.submit();
        bizDictRepository.save(bizDict);
        return bizDictConverter.toDto(bizDict);
    }

    @Transactional(rollbackFor = Exception.class)
    public BizDictDto enable(Long id) {
        var bizDict = bizDictRepository.require(id);
        bizDict.enable();
        bizDictRepository.save(bizDict);
        return bizDictConverter.toDto(bizDict);
    }

    @Transactional(rollbackFor = Exception.class)
    public BizDictDto disable(Long id) {
        var bizDict = bizDictRepository.require(id);
        bizDict.disable();
        bizDictRepository.save(bizDict);
        return bizDictConverter.toDto(bizDict);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var bizDict = bizDictRepository.require(id);
        AssertionUtils.must(bizDict.getStatus() == BizDictStatus.DRAFT, "只有草稿状态可删除");
        bizDictRepository.delete(bizDict);
    }

    @Transactional(readOnly = true)
    public Optional<BizDictDto> getById(Long id) {
        return bizDictRepository.findById(id).map(bizDictConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<BizDictDto> listByDictionary(String dictionary) {
        return bizDictRepository.findByDictionary(dictionary).stream()
            .map(bizDictConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BizDictDto> listAll() {
        return dictionaryReader.getDictionaries().stream()
            .map(bizDictConverter::toDto)
            .toList();
    }


    @Transactional(rollbackFor = Exception.class)
    public List<BizDictDto> batchImport(BizDictBatchImportCommand command) {
        return command.getItems().stream().map(dto -> {
            var existing = bizDictRepository.findByDictionaryAndCode(dto.getDictionary(), dto.getCode());
            var bizDict = existing.orElseGet(BizDict::new);

            bizDict.setDictionary(dto.getDictionary());
            bizDict.setCode(dto.getCode());
            bizDict.setLabel(dto.getLabel());
            bizDict.setDescription(dto.getDescription());
            bizDict.setExtension(Optional.ofNullable(dto.getExtension()).orElseGet(HashMap::new));

            if (command.isAutoSubmit()) {
                if (bizDict.isNew()) {
                    bizDict.submit();
                }
            }
            bizDictRepository.save(bizDict);
            return bizDictConverter.toDto(bizDict);
        }).toList();
    }
}
