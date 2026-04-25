package com.example.stock_trading_client;

import com.example.stock_trading_client.service.StockClientService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StockTradingClientApplication implements CommandLineRunner {

	private StockClientService stockClientService;

	public StockTradingClientApplication(StockClientService stockClientService) {
		this.stockClientService = stockClientService;
	}


	public static void main(String[] args) {
		SpringApplication.run(StockTradingClientApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
	//	System.out.println("GRPC client response:::: " + stockClientService.getStockPrice("AMZN")); // FOR UNARY

//		stockClientService.subscribeStockPrice("Tesla");
//		Thread.sleep(10000);

//		stockClientService.placeBulkOrders();
//		Thread.sleep(10000);

		stockClientService.startLiveTrading();
		Thread.sleep(10000);
	}
}
