package com.example.stock_trading_client.service;

import com.example.gprc.StockRequest;
import com.example.gprc.StockResponse;
import com.example.gprc.StockTradingServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

@Service
public class StockClientService {

   // @GrpcClient("stockService")

   // private StockTradingServiceGrpc.StockTradingServiceBlockingStub stub;  // FOR UNARY

    private StockTradingServiceGrpc.StockTradingServiceStub stub;

    public StockClientService() {
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext() // VERY IMPORTANT
                .build();

     //   this.stub = StockTradingServiceGrpc.newBlockingStub(channel); //  FOR UNARY

        this.stub = StockTradingServiceGrpc.newStub(channel);
    }


//    public StockResponse getStockPrice(String stockSymbol) {
//        StockRequest request = StockRequest.newBuilder()
//        .setStockSymbol(stockSymbol).build();
//        return stub.getStockPrice(request);
//    }

    public void subscribeStockPrice(String stockSymbol){
        StockRequest request = StockRequest.newBuilder()
                .setStockSymbol(stockSymbol)
                .build();

        stub.subscribeStockPrice(request, new StreamObserver<StockResponse>() {
            @Override
            public void onNext(StockResponse response) {
                System.out.println("Stock Price Update: " + response.getStockSymbol() +
                        " Price: " + response.getPrice() + " " +
                        " Time: " + response.getTimestamp());
            }

            @Override
            public void onError(Throwable throwable) {
                System.out.println("Error: " + throwable.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("stock price stream live update completed !");
            }
        });
    }


}
