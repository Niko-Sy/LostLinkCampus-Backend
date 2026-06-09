package com.example.lostfound.controller.admin;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.common.Result;
import com.example.lostfound.dto.AdminUserQueryDTO;
import com.example.lostfound.dto.ClaimQueryDTO;
import com.example.lostfound.dto.ItemQueryDTO;
import com.example.lostfound.dto.RoleUpdateDTO;
import com.example.lostfound.service.ClaimService;
import com.example.lostfound.service.ItemService;
import com.example.lostfound.service.UserService;
import com.example.lostfound.vo.ClaimDetailVO;
import com.example.lostfound.vo.ItemListVO;
import com.example.lostfound.vo.UserInfoVO;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {
    private final UserService service;
    private final ItemService itemService;
    private final ClaimService claimService;

    public AdminUserController(UserService service, ItemService itemService, ClaimService claimService) {
        this.service = service;
        this.itemService = itemService;
        this.claimService = claimService;
    }

    @GetMapping
    public Result<PageResult<UserInfoVO>> page(@ModelAttribute AdminUserQueryDTO dto) {
        return Result.success(service.page(dto));
    }

    @GetMapping("/{id}")
    public Result<UserInfoVO> detail(@PathVariable Long id) {
        return Result.success(service.detail(id));
    }

    @GetMapping("/{id}/items")
    public Result<PageResult<ItemListVO>> items(@PathVariable Long id, @ModelAttribute ItemQueryDTO dto) {
        dto.setUserId(id);
        return Result.success(itemService.page(dto, false));
    }

    @GetMapping("/{id}/claims")
    public Result<PageResult<ClaimDetailVO>> claims(@PathVariable Long id, @ModelAttribute ClaimQueryDTO dto) {
        dto.setApplicantId(id);
        return Result.success(claimService.page(dto));
    }

    @PostMapping("/{id}/enable")
    public Result<Void> enable(@PathVariable Long id) {
        service.enable(id);
        return Result.success();
    }

    @PostMapping("/{id}/disable")
    public Result<Void> disable(@PathVariable Long id) {
        service.disable(id);
        return Result.success();
    }

    @PostMapping("/{id}/role/update")
    public Result<Void> role(@PathVariable Long id, @Valid @RequestBody RoleUpdateDTO dto) {
        service.updateRole(id, dto.getRole());
        return Result.success();
    }

    @PostMapping("/{id}/password/reset")
    public Result<Void> reset(@PathVariable Long id, @RequestBody Map<String, String> body) {
        service.resetPassword(id, body.getOrDefault("password", "123456"));
        return Result.success();
    }
}
