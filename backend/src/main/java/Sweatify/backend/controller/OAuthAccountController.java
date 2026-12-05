package Sweatify.backend.controller;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import Sweatify.backend.model.OAuthAccount;
import Sweatify.backend.model.enums.OAuthProvider;
import Sweatify.backend.service.OAuthAccountService;

@RestController
@RequestMapping("/api/oauth-accounts")
public class OAuthAccountController {

    private final OAuthAccountService oAuthAccountService;

    public OAuthAccountController(OAuthAccountService oAuthAccountService) {
        this.oAuthAccountService = oAuthAccountService;
    }

    // GET /api/oauth-accounts/{id}
    @GetMapping("/{id}")
    public OAuthAccount getById(@PathVariable("id") ObjectId id) {
        return oAuthAccountService.findById(id);
    }

    // GET /api/oauth-accounts/user/{userId}
    @GetMapping("/user/{userId}")
    public List<OAuthAccount> getByUser(@PathVariable("userId") ObjectId userId) {
        return oAuthAccountService.findByUserId(userId);
    }

    // GET /api/oauth-accounts/lookup?provider=GOOGLE&providerUserId=google-demo-user-alya-001
    @GetMapping("/lookup")
    public OAuthAccount lookup(@RequestParam("provider") OAuthProvider provider,
                               @RequestParam("providerUserId") String providerUserId) {
        return oAuthAccountService.findByProviderAndProviderUserId(provider, providerUserId);
    }

    // POST /api/oauth-accounts
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OAuthAccount create(@RequestBody OAuthAccount account) {
        return oAuthAccountService.create(account);
    }

    // DELETE /api/oauth-accounts/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") ObjectId id) {
        oAuthAccountService.delete(id);
    }
}
