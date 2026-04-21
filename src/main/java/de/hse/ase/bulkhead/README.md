Do not burden service with calls more than it can consume at a time. If call load is greater than service’s consumption at that time, then keep calls waiting for reasonable time until existing concurrent calls can finish & they can get turn. Otherwise just timeout the calls & go for alternate recovery path. This will avoid overloading of service & also give a graceful way to provide alternate recovery under heavy load.

https://itsallbinary.com/resilience4j-bulkhead-basics-runtime-behavior-simple-example-for-beginners/

# Comparison Bulkhead vs. Rate Limiter

| Bulkhead| Rate Limiter|
|---|---|
|Limit number of concurrent calls at a time.|Limit number total calls in given period of time|
|Ex: Allow 5 concurrent calls at a time|Ex: Allow 5 calls every 2 second.|
|In above example, first 5 calls will start processing in parallel while any further calls will keep waiting. As soon as one of those 5 in-process calls is finished, next waiting calls will be immediately eligible to be executed.|In above example, 2 second window starts & first 5 calls will start processing (may be parallel or not parallel). Those 5 calls might finish before 2 seconds, but next waiting calls will NOT be immediately eligible to be executed. After 2 seconds window is over, next 2 seconds window will start & then only next waiting calls will be eligible to be executed.|

https://itsallbinary.com/resilience4j-bulkhead-vs-rate-limiter/