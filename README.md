\# Universal Accommodation Finder and Rental Management System



\## 1. Project Information



\*\*Project Title:\*\* Universal Accommodation Finder and Rental Management System



\*\*Institution:\*\* Adama Science and Technology University (ASTU)



\*\*Department:\*\* Software Engineering



\*\*Project Type:\*\* Group Software Engineering Assignment



\*\*Academic Year:\*\* 2026



\## 2. Project Overview



The Universal Accommodation Finder and Rental Management System is a web-based application designed to simplify accommodation searching and rental management.



The system provides a platform where accommodation seekers can search for available properties, submit rental requests, manage favorites, and interact with property owners. Property owners can manage their listings and rental requests, while agents and administrators have access to their respective management functionalities.



\## 3. Main System Features



\- User registration and authentication.

\- Role-based access control.

\- Property registration and management.

\- Property searching and filtering.

\- Rental request submission and management.

\- Rental history management.

\- Favorite property management.

\- Property reviews.

\- Owner inquiries.

\- Agent management.

\- Notifications.

\- Administrative management.

\- System information and database connection monitoring.



\## 4. Technologies Used



| Technology | Purpose |

|---|---|

| Java | Backend programming |

| JSP | Dynamic web pages |

| Jakarta Servlets | Request handling |

| JDBC | Database connectivity |

| MySQL | Database management |

| HTML and CSS | User interface |

| Apache Tomcat 10.1.63 | Application server |

| Maven 3.10.3 | Project build management |

| IntelliJ IDEA | Development environment |



\## 5. Project Structure



The project follows a layered architecture:



\- Controller layer

\- Service layer

\- DAO layer

\- Model layer

\- Database layer

\- Presentation layer



The source code is organized into Java packages under `com.accommodation`.



\## 6. System Requirements



\- Java Development Kit (JDK)

\- Apache Maven

\- MySQL Server

\- MySQL Workbench

\- Apache Tomcat 10.1.63

\- A modern web browser



\## 7. Database Setup



1\. Open MySQL Workbench.

2\. Connect to your MySQL server.

3\. Import the SQL file provided in the `Database` folder.

4\. Execute the SQL script.

5\. Verify that the `accommodation\_db` database and its tables have been created.



\## 8. Database Configuration



Configure the database connection in the project's `DatabaseConnection.java` file.



Use your local MySQL server settings and update the database username and password according to your environment.






\## 9. Building and Running the Project



1\. Open the source-code project in IntelliJ IDEA.

2\. Verify the Maven dependencies.

3\. Configure the MySQL database connection.

4\. Build the project using Maven:



&#x20;  `mvn clean package`



5\. Locate the generated WAR file:



&#x20;  `target/accommodation-finder.war`



6\. Deploy the WAR file to Apache Tomcat.

7\. Start the Tomcat server.

8\. Open the application in a web browser:



&#x20;  `http://localhost:8080/accommodation-finder/`



\## 10. Project Documentation



The complete project report, including system analysis, design, implementation, testing, and screenshots, is provided in the `Project\_Report` folder.



\## 11. Database Files



The database export is provided in the `Database` folder.



\## 12. Group Information



\*\*Group Members:\*\*



1\. GEMECHIS TESFAYE-ID UGR/36947/17

2\.Eshetu Tsegaye – UGR/36805/17 

3\.Getamesay Mamo – UGR/38240/17 



\## 13. Conclusion



The Universal Accommodation Finder and Rental Management System demonstrates the application of Software Engineering principles in designing and implementing a web-based accommodation and rental management solution.

## Sample Photos
Copy the `AccommodationFinderUploads` folder into your user home folder
(on Windows: `C:\Users\<your-name>\`) before running the application.

## Demo Accounts
| Role   | Email             | Password      |
|--------|-------------------|---------------|
| Seeker | seeker1@gmail.com | test12345     |
| Owner  | testuser@gmail.com| test12345     |
| Agent  | agent@gmail.com   | test12345     |
| Admin  | admin@gmail.com   | test12345     |

