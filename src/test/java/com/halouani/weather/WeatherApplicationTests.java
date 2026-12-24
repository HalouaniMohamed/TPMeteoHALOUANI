package com.halouani.weather;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "meteo.api.token=test-token")
class WeatherApplicationTests {

	@Test
	void contextLoads() {
	}

}
