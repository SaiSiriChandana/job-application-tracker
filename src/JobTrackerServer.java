import java.util.ArrayList;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;


public class JobTrackerServer {
    private static DatabaseHandler dbHandler;

    public static void main(String[] args) throws Exception {
        dbHandler = new DatabaseHandler("jobtracker.db");
        dbHandler.createTable();

        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);
        System.out.println("Server started at http://localhost:8000");

        server.createContext("/jobs", new JobsHandler());
        server.createContext("/jobs/search", new SearchHandler());
        server.createContext("/jobs/filter", new FilterHandler());
        server.createContext("/jobs/stats", new StatsHandler());
        server.createContext("/jobs/export", new ExportHandler());
        server.setExecutor(null);
        server.start();
    }

    static class JobsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            switch (method) {
                case "GET":
                    ArrayList<JobApplication> jobs = dbHandler.getAllJobs();
                    StringBuilder response = new StringBuilder("[");
                    for (int i = 0; i < jobs.size(); i++) {
                        response.append(jobs.get(i).toJson());
                        if (i != jobs.size() - 1) response.append(",");
                    }
                    response.append("]");
                    exchange.sendResponseHeaders(200, response.toString().getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.toString().getBytes());
                    os.close();
                    break;

                case "POST":
                    InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
                    BufferedReader br = new BufferedReader(isr);
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    String body = sb.toString();

                    JobApplication job = JobApplication.fromJson(body);
                    dbHandler.addJob(job);

                    String resp = "{\"message\":\"Job added successfully\"}";
                    exchange.sendResponseHeaders(200, resp.getBytes().length);
                    OutputStream os2 = exchange.getResponseBody();
                    os2.write(resp.getBytes());
                    os2.close();
                    break;

                case "PUT":
                    InputStreamReader isr2 = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
                    BufferedReader br2 = new BufferedReader(isr2);
                    StringBuilder sb2 = new StringBuilder();
                    String line2;
                    while ((line2 = br2.readLine()) != null) sb2.append(line2);
                    String body2 = sb2.toString();

                    JobApplication job2 = JobApplication.fromJson(body2);
                    dbHandler.updateJob(job2);

                    String resp2 = "{\"message\":\"Job updated successfully\"}";
                    exchange.sendResponseHeaders(200, resp2.getBytes().length);
                    OutputStream os3 = exchange.getResponseBody();
                    os3.write(resp2.getBytes());
                    os3.close();
                    break;

                case "DELETE":
                    String query = exchange.getRequestURI().getQuery();
                    if (query != null && query.startsWith("id=")) {
                        int id = Integer.parseInt(query.substring(3));
                        dbHandler.deleteJob(id);
                        String resp3 = "{\"message\":\"Job deleted successfully\"}";
                        exchange.sendResponseHeaders(200, resp3.getBytes().length);
                        OutputStream os4 = exchange.getResponseBody();
                        os4.write(resp3.getBytes());
                        os4.close();
                    } else {
                        String err = "{\"error\":\"Missing job ID\"}";
                        exchange.sendResponseHeaders(400, err.getBytes().length);
                        OutputStream os5 = exchange.getResponseBody();
                        os5.write(err.getBytes());
                        os5.close();
                    }
                    break;

                case "OPTIONS":
                    exchange.sendResponseHeaders(200, 0);
                    exchange.getResponseBody().close();
                    break;

                default:
                    String err = "{\"error\":\"Method not supported\"}";
                    exchange.sendResponseHeaders(405, err.getBytes().length);
                    OutputStream os6 = exchange.getResponseBody();
                    os6.write(err.getBytes());
                    os6.close();
                    break;
            }
        }
    }

    static class SearchHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            if (exchange.getRequestMethod().equals("GET")) {
                String query = exchange.getRequestURI().getQuery();
                if (query != null && query.startsWith("q=")) {
                    String searchTerm = query.substring(2);
                    ArrayList<JobApplication> jobs = dbHandler.searchJobs(searchTerm);
                    StringBuilder response = new StringBuilder("[");
                    for (int i = 0; i < jobs.size(); i++) {
                        response.append(jobs.get(i).toJson());
                        if (i != jobs.size() - 1) response.append(",");
                    }
                    response.append("]");
                    exchange.sendResponseHeaders(200, response.toString().getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.toString().getBytes());
                    os.close();
                } else {
                    String err = "{\"error\":\"Missing search query\"}";
                    exchange.sendResponseHeaders(400, err.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(err.getBytes());
                    os.close();
                }
            } else if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(200, 0);
                exchange.getResponseBody().close();
            }
        }
    }

    static class FilterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            if (exchange.getRequestMethod().equals("GET")) {
                String query = exchange.getRequestURI().getQuery();
                if (query != null && query.startsWith("status=")) {
                    String status = query.substring(7);
                    ArrayList<JobApplication> jobs = dbHandler.filterJobsByStatus(status);
                    StringBuilder response = new StringBuilder("[");
                    for (int i = 0; i < jobs.size(); i++) {
                        response.append(jobs.get(i).toJson());
                        if (i != jobs.size() - 1) response.append(",");
                    }
                    response.append("]");
                    exchange.sendResponseHeaders(200, response.toString().getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.toString().getBytes());
                    os.close();
                } else {
                    String err = "{\"error\":\"Missing status filter\"}";
                    exchange.sendResponseHeaders(400, err.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(err.getBytes());
                    os.close();
                }
            } else if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(200, 0);
                exchange.getResponseBody().close();
            }
        }
    }

    static class StatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            if (exchange.getRequestMethod().equals("GET")) {
                ArrayList<JobApplication> allJobs = dbHandler.getAllJobs();
                int total = allJobs.size();
                int applied = 0, interview = 0, offer = 0, rejected = 0;
                
                for (JobApplication job : allJobs) {
                    switch (job.getStatus()) {
                        case "Applied": applied++; break;
                        case "Interview": interview++; break;
                        case "Offer": offer++; break;
                        case "Rejected": rejected++; break;
                    }
                }
                
                String stats = String.format("{\"total\":%d,\"applied\":%d,\"interview\":%d,\"offer\":%d,\"rejected\":%d}",
                        total, applied, interview, offer, rejected);
                exchange.sendResponseHeaders(200, stats.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(stats.getBytes());
                os.close();
            } else if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(200, 0);
                exchange.getResponseBody().close();
            }
        }
    }

    static class ExportHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().add("Content-Type", "text/csv");
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
            exchange.getResponseHeaders().add("Content-Disposition", "attachment; filename=jobs.csv");

            if (exchange.getRequestMethod().equals("GET")) {
                ArrayList<JobApplication> jobs = dbHandler.getAllJobs();
                StringBuilder csv = new StringBuilder();
                csv.append("ID,Company,Role,Status,Applied Date,Interview Date,Notes\n");
                
                for (JobApplication job : jobs) {
                    csv.append(String.format("%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                            job.getId(),
                            escapeCsv(job.getCompany()),
                            escapeCsv(job.getRole()),
                            escapeCsv(job.getStatus()),
                            escapeCsv(job.getAppliedDate() != null ? job.getAppliedDate() : ""),
                            escapeCsv(job.getInterviewDate() != null ? job.getInterviewDate() : ""),
                            escapeCsv(job.getNotes() != null ? job.getNotes() : "")
                    ));
                }
                
                exchange.sendResponseHeaders(200, csv.toString().getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(csv.toString().getBytes());
                os.close();
            } else if (exchange.getRequestMethod().equals("OPTIONS")) {
                exchange.sendResponseHeaders(200, 0);
                exchange.getResponseBody().close();
            }
        }
        
        private String escapeCsv(String str) {
            if (str == null) return "";
            return str.replace("\"", "\"\"");
        }
    }
}
