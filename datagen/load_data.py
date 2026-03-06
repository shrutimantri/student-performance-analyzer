from google.cloud import bigquery
from google.api_core.exceptions import NotFound
import csv
import os

def load_data():
    # Initialize BigQuery client
    client = bigquery.Client()
    
    # Configuration
    dataset_id = "students"
    table_id = "performance"
    file_path = os.path.join(os.path.dirname(__file__), "data", "StudentPerformanceFactors.csv")
    
    # 1. Create dataset if it does not exist
    dataset_ref = client.dataset(dataset_id)
    try:
        client.get_dataset(dataset_ref)
        print(f"Dataset '{dataset_id}' already exists.")
    except NotFound:
        print(f"Dataset '{dataset_id}' not found. Creating...")
        dataset = bigquery.Dataset(dataset_ref)
        dataset.location = "US"  # Adjust location if needed
        client.create_dataset(dataset)
        print(f"Dataset '{dataset_id}' created.")

    # 2. Create table if it does not exist
    table_ref = dataset_ref.table(table_id)
    
    schema = [
        bigquery.SchemaField("Hours_Studied", "INTEGER"),
        bigquery.SchemaField("Attendance", "INTEGER"),
        bigquery.SchemaField("Parental_Involvement", "STRING"),
        bigquery.SchemaField("Access_to_Resources", "STRING"),
        bigquery.SchemaField("Extracurricular_Activities", "STRING"),
        bigquery.SchemaField("Sleep_Hours", "INTEGER"),
        bigquery.SchemaField("Previous_Scores", "INTEGER"),
        bigquery.SchemaField("Motivation_Level", "STRING"),
        bigquery.SchemaField("Internet_Access", "STRING"),
        bigquery.SchemaField("Tutoring_Sessions", "INTEGER"),
        bigquery.SchemaField("Family_Income", "STRING"),
        bigquery.SchemaField("Teacher_Quality", "STRING"),
        bigquery.SchemaField("School_Type", "STRING"),
        bigquery.SchemaField("Peer_Influence", "STRING"),
        bigquery.SchemaField("Physical_Activity", "INTEGER"),
        bigquery.SchemaField("Learning_Disabilities", "STRING"),
        bigquery.SchemaField("Parental_Education_Level", "STRING"),
        bigquery.SchemaField("Distance_from_Home", "STRING"),
        bigquery.SchemaField("Gender", "STRING"),
        bigquery.SchemaField("Exam_Score", "INTEGER"),
    ]

    try:
        client.get_table(table_ref)
        print(f"Table '{table_id}' already exists.")
    except NotFound:
        print(f"Table '{table_id}' not found. Creating...")
        table = bigquery.Table(table_ref, schema=schema)
        client.create_table(table)
        print(f"Table '{table_id}' created.")

    # 3. Read CSV and insert records in batches
    batch_size = 250
    rows_to_insert = []
    
    def clean_int(val):
        if not val or val.strip() == '':
            return None
        return int(val)

    if not os.path.exists(file_path):
        print(f"Error: Data file not found at {file_path}")
        return

    print(f"Reading data from {file_path}...")
    with open(file_path, mode='r', encoding='utf-8') as csv_file:
        csv_reader = csv.DictReader(csv_file)
        
        count = 0
        for row in csv_reader:
            record = {
                "Hours_Studied": clean_int(row["Hours_Studied"]),
                "Attendance": clean_int(row["Attendance"]),
                "Parental_Involvement": row["Parental_Involvement"],
                "Access_to_Resources": row["Access_to_Resources"],
                "Extracurricular_Activities": row["Extracurricular_Activities"],
                "Sleep_Hours": clean_int(row["Sleep_Hours"]),
                "Previous_Scores": clean_int(row["Previous_Scores"]),
                "Motivation_Level": row["Motivation_Level"],
                "Internet_Access": row["Internet_Access"],
                "Tutoring_Sessions": clean_int(row["Tutoring_Sessions"]),
                "Family_Income": row["Family_Income"],
                "Teacher_Quality": row["Teacher_Quality"],
                "School_Type": row["School_Type"],
                "Peer_Influence": row["Peer_Influence"],
                "Physical_Activity": clean_int(row["Physical_Activity"]),
                "Learning_Disabilities": row["Learning_Disabilities"],
                "Parental_Education_Level": row["Parental_Education_Level"],
                "Distance_from_Home": row["Distance_from_Home"],
                "Gender": row["Gender"],
                "Exam_Score": clean_int(row["Exam_Score"]),
            }
            rows_to_insert.append(record)
            
            if len(rows_to_insert) >= batch_size:
                errors = client.insert_rows_json(table_ref, rows_to_insert)
                if errors == []:
                    count += len(rows_to_insert)
                    print(f"Inserted {count} rows...")
                else:
                    print(f"Encountered errors while inserting rows: {errors}")
                rows_to_insert = []
        
        # Insert remaining rows
        if rows_to_insert:
            errors = client.insert_rows_json(table_ref, rows_to_insert)
            if errors == []:
                count += len(rows_to_insert)
                print(f"Inserted {count} rows. Done.")
            else:
                print(f"Encountered errors while inserting rows: {errors}")

if __name__ == "__main__":
    load_data()
