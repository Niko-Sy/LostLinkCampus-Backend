package com.example.lostfound.service;

import com.example.lostfound.dto.ClueSubmitDTO;
import com.example.lostfound.entity.ClueRecord;
import java.util.*;

public interface ClueService {
    Long submit(Long itemId, ClueSubmitDTO dto, Long userId);

    List<ClueRecord> myClues(Long userId);

    List<ClueRecord> itemClues(Long itemId, Long currentUserId);

    void accept(Long id, Long currentUserId);

    void ignore(Long id, Long currentUserId);
}
