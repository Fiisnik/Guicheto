package io.github.fiisnik.guicheto.architecture;

import io.github.fiisnik.guicheto.GuichetoApplication;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModulesTest {

    @Test
    void modules_respect_their_boundaries() {
        ApplicationModules.of(GuichetoApplication.class).verify();
    }
}
