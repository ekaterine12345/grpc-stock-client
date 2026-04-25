package com.example.stock_trading_client.service;

import com.example.gprc.OrderSummary;
import com.example.gprc.StockOrder;
import com.example.gprc.StockRequest;
import com.example.gprc.StockResponse;
import com.example.gprc.StockTradingServiceGrpc;
import com.example.gprc.TradeStatus;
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


    public void placeBulkOrders(){
        StreamObserver<OrderSummary> responseObserver = new StreamObserver<OrderSummary>() {
            @Override
            public void onNext(OrderSummary orderSummary) {
                System.out.println("Order Summary Received from Server:");
                System.out.println("Total Orders: " + orderSummary.getTotalOrders());
                System.out.println("Successful Orders: " + orderSummary.getSuccessCount());
                System.out.println("Total Amount: $" + orderSummary.getTotalAmount());
            }

            @Override
            public void onError(Throwable throwable) {
                System.out.println("Order Summary Receivedn error from Server:" + throwable.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("Stream completed , server is done sending summary !");

            }
        };

        StreamObserver<StockOrder> requestObserver = stub.bulkStockOrder(responseObserver);

        try {

            requestObserver.onNext(StockOrder.newBuilder()
                    .setOrderId("1")
                    .setStockSymbol("AAPL")
                    .setOrderType("BUY")
                    .setPrice(150.5)
                    .setQuantity(10)
                    .build());

            requestObserver.onNext(StockOrder.newBuilder()
                    .setOrderId("2")
                    .setStockSymbol("GOOGL")
                    .setOrderType("SELL")
                    .setPrice(2700.0)
                    .setQuantity(5)
                    .build());

            requestObserver.onNext(StockOrder.newBuilder()
                            .setOrderId("3")
                            .setStockSymbol("TSLA")
                            .setOrderType("BUY")
                            .setPrice(700.0)
                            .setQuantity(8)
                    .build());
            requestObserver.onCompleted();
        }
        catch (Exception ex){
            requestObserver.onError(ex);
        }
    }

    public void startLiveTrading() throws InterruptedException {
        StreamObserver<StockOrder> requestObserver = stub.liveTrading(new StreamObserver<TradeStatus>() {
            @Override
            public void onNext(TradeStatus tradeStatus) {
                System.out.println("server response : " + tradeStatus);
            }

            @Override
            public void onError(Throwable throwable) {
                System.out.println("error : " + throwable.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("stream completed. ");

            }
        });

        for (int i=1; i<=10; i++){
            StockOrder stockOrder = StockOrder.newBuilder()
                    .setOrderId("ORDER-" + i)
                            .setStockSymbol("APPL")
                            .setQuantity(i + 10)
                            .setPrice(i + 10)
                            .setOrderType("BUY")
                            .build();
            requestObserver.onNext(stockOrder);
            Thread.sleep(500);
        }
        requestObserver.onCompleted();
    }

}
