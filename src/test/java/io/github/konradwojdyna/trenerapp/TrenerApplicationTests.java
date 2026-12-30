package io.github.konradwojdyna.trenerapp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
        "app.trainer.email=trainer@example.com",
        "app.trainer.password=test-password-123"
})
class TrenerApplicationTests {

	@Test
	void contextLoads() {
	}

}
