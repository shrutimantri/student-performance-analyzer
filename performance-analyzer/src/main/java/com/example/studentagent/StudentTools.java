package com.example.studentagent;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.P;
import org.springframework.stereotype.Component;

import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQueryOptions;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.TableResult;
import com.google.cloud.bigquery.FieldValueList;
import org.springframework.beans.factory.annotation.Value;

@Component
public class StudentTools {

    @Value("${spring.cloud.gcp.project-id}")
    private String projectId;
    
    private final BigQuery bigQuery = BigQueryOptions.getDefaultInstance().getService();

    @Tool("Calculates the average exam score for students matching specific criteria. Returns the average score as a double.")
    public Double calculateAverageScore(Integer hours_studied, Integer attendance, Integer sleep_hours) {
        StringBuilder queryBuilder = new StringBuilder();
        queryBuilder.append("SELECT AVG(Exam_Score) FROM `").append(projectId).append(".students.performance` WHERE 1=1");
        
        if (hours_studied != null) queryBuilder.append(" AND Hours_Studied >= ").append(hours_studied);
        if (attendance != null) queryBuilder.append(" AND Attendance >= ").append(attendance);
        if (sleep_hours != null) queryBuilder.append(" AND Sleep_Hours >= ").append(sleep_hours);
        
        try {
            QueryJobConfiguration queryConfig = QueryJobConfiguration.newBuilder(queryBuilder.toString()).build();
            TableResult result = bigQuery.query(queryConfig);
            for (FieldValueList row : result.iterateAll()) {
                if (!row.get(0).isNull()) {
                    return row.get(0).getDoubleValue();
                }
            }
            return 0.0;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Tool("Retrieves the top N students based on exam score. Returns a list of student records.")
    public String getTopStudents(Integer limit) {
        int limitVal = (limit != null) ? limit : 5;
        String query = String.format("SELECT Exam_Score, Hours_Studied, Attendance, Sleep_Hours, School_Type, Gender FROM `%s.students.performance` ORDER BY Exam_Score DESC LIMIT %d", projectId, limitVal);
        
        try {
            QueryJobConfiguration queryConfig = QueryJobConfiguration.newBuilder(query).build();
            TableResult result = bigQuery.query(queryConfig);
            StringBuilder sb = new StringBuilder();
            for (FieldValueList row : result.iterateAll()) {
                sb.append("Score: ").append(row.get("Exam_Score").getDoubleValue())
                  .append(", Hours: ").append(row.get("Hours_Studied").getLongValue())
                  .append(", School: ").append(row.get("School_Type").getStringValue())
                  .append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error retrieving students: " + e.getMessage();
        }
    }

    @Tool("Analyzes the average exam score grouped by parental involvement level. Returns the analysis results.")
    public String analyzeParentalInvolvement(@P("Optional reason") String reason) {
        String query = String.format("SELECT Parental_Involvement, AVG(Exam_Score) as avg_score, COUNT(*) as student_count FROM `%s.students.performance` GROUP BY Parental_Involvement ORDER BY avg_score DESC", projectId);
        
        try {
            QueryJobConfiguration queryConfig = QueryJobConfiguration.newBuilder(query).build();
            TableResult result = bigQuery.query(queryConfig);
            StringBuilder sb = new StringBuilder();
            for (FieldValueList row : result.iterateAll()) {
                sb.append("Involvement: ").append(row.get("Parental_Involvement").getStringValue())
                  .append(", Avg Score: ").append(row.get("avg_score").getDoubleValue())
                  .append(", Count: ").append(row.get("student_count").getLongValue())
                  .append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error analyzing parental involvement: " + e.getMessage();
        }
    }

    @Tool("Counts students based on a specific category attribute (e.g., School_Type, Gender). Returns the counts.")
    public String countStudentsByCategory(String category_column) {
        // Simple sanitization to prevent injection if category_column comes from LLM directly
        if (!category_column.matches("[a-zA-Z0-9_]+")) {
            return "Invalid category column";
        }
        
        String query = String.format("SELECT %s, COUNT(*) as count FROM `%s.students.performance` GROUP BY %s ORDER BY count DESC", category_column, projectId, category_column);
        
        try {
            QueryJobConfiguration queryConfig = QueryJobConfiguration.newBuilder(query).build();
            TableResult result = bigQuery.query(queryConfig);
            StringBuilder sb = new StringBuilder();
            for (FieldValueList row : result.iterateAll()) {
                sb.append(category_column).append(": ").append(row.get(0).getStringValue())
                  .append(", Count: ").append(row.get(1).getLongValue())
                  .append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error counting students: " + e.getMessage();
        }
    }
}
