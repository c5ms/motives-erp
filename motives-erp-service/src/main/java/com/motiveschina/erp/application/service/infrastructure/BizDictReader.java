package com.motiveschina.erp.application.service.infrastructure;

import com.motiveschina.erp.domain.common.dictionary.BizDict;
import com.motiveschina.erp.domain.common.dictionary.BizDictRepository;
import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
import com.motiveschina.erp.framework.dict.Dictionary;
import com.motiveschina.erp.framework.dict.DictionaryEntry;
import com.motiveschina.erp.framework.dict.DictionaryReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BizDictReader implements DictionaryReader {

    private final BizDictRepository bizDictRepository;

    @Override
    public Optional<Dictionary> getDictionary(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        var bizDicts = bizDictRepository.findByDictionary(code).stream()
            .filter(bizDict -> bizDict.getStatus() == BizDictStatus.ENABLED)
            .toList();
        if (bizDicts.isEmpty()) {
            return Optional.empty();
        }
        var entries = bizDicts.stream()
            .map(this::toDictionaryEntry)
            .collect(Collectors.toList());
        return Optional.of(Dictionary.of(code, code, entries));
    }

    @Override
    public Optional<DictionaryEntry> getEntry(String dictionaryCode, String entryCode) {
        if (dictionaryCode == null || dictionaryCode.isBlank() || entryCode == null || entryCode.isBlank()) {
            return Optional.empty();
        }
        return bizDictRepository.findByDictionaryAndCode(dictionaryCode, entryCode)
            .filter(bizDict -> bizDict.getStatus() == BizDictStatus.ENABLED)
            .map(this::toDictionaryEntry);
    }

    @Override
    public List<Dictionary> listAllDictionaries() {
        var allBizDicts = bizDictRepository.findAll().stream()
            .filter(bizDict -> bizDict.getStatus() == BizDictStatus.ENABLED)
            .collect(Collectors.groupingBy(BizDict::getDictionary));
        return allBizDicts.entrySet().stream()
            .filter(entry -> !entry.getValue().isEmpty())
            .map(entry -> {
                var dictionaryCode = entry.getKey();
                var entries = entry.getValue().stream()
                    .map(this::toDictionaryEntry)
                    .collect(Collectors.toList());
                return Dictionary.of(dictionaryCode, dictionaryCode, entries);
            })
            .collect(Collectors.toList());
    }

    private DictionaryEntry toDictionaryEntry(BizDict bizDict) {
        return DictionaryEntry.builder()
            .code(bizDict.getCode())
            .label(bizDict.getLabel())
            .description(bizDict.getDescription())
            .extension(bizDict.getExtension())
            .build();
    }
}
