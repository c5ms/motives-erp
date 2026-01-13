package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.BizDictBatchImportCommand;
import com.motiveschina.erp.application.model.dto.BizDictDto;
import com.motiveschina.erp.domain.common.dictionary.BizDict;
import com.motiveschina.erp.domain.common.dictionary.BizDictRepository;
import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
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

    @Transactional(rollbackFor = Exception.class)
    public BizDict save(BizDictDto dto) {
        var bizDict = Optional.ofNullable(dto.getId())
            .map(bizDictRepository::require)
            .orElseGet(BizDict::new);

        AssertionUtils.must(bizDictRepository.findByIdNotEqualAndDictionaryAndCode(dto.getId(), dto.getDictionary(), dto.getCode()).isEmpty(), BizDict.DUPLICATE_CODE);

        bizDict.setDictionary(dto.getDictionary());
        bizDict.setCode(dto.getCode());
        bizDict.setLabel(dto.getLabel());
        bizDict.setDescription(dto.getDescription());
        bizDict.setExtension(Optional.ofNullable(dto.getExtension()).orElseGet(HashMap::new));

        bizDictRepository.save(bizDict);
        return bizDict;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizDict submit(Long id) {
        var bizDict = bizDictRepository.require(id);
        bizDict.submit();
        bizDictRepository.save(bizDict);
        return bizDict;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizDict enable(Long id) {
        var bizDict = bizDictRepository.require(id);
        bizDict.enable();
        bizDictRepository.save(bizDict);
        return bizDict;
    }

    @Transactional(rollbackFor = Exception.class)
    public BizDict disable(Long id) {
        var bizDict = bizDictRepository.require(id);
        bizDict.disable();
        bizDictRepository.save(bizDict);
        return bizDict;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var bizDict = bizDictRepository.require(id);
        AssertionUtils.must(bizDict.getStatus() == BizDictStatus.DRAFT, BizDict.INVALID_STATUS);
        bizDictRepository.delete(bizDict);
    }

    @Transactional(readOnly = true)
    public List<BizDict> listByDictionary(String dictionary) {
        return bizDictRepository.findByDictionary(dictionary);
    }

    @Transactional(readOnly = true)
    public List<BizDict> listAll() {
        return dictionaryReader.getDictionaries();
    }


    @Transactional(rollbackFor = Exception.class)
    public List<BizDict> batchImport(BizDictBatchImportCommand command) {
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
            return bizDict;
        }).toList();
    }
}

