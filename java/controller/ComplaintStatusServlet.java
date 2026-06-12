package controller;

import dao.ComplaintDAO;
import daoimpl.ComplaintDAOImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/complaint/status")
public class ComplaintStatusServlet extends HttpServlet {


    private final ComplaintDAO complaintDAO = new ComplaintDAOImpl();


    @Override
    protected void doGet(

            HttpServletRequest request,

            HttpServletResponse response

    ) throws ServletException, IOException {


        response.setContentType("application/json");

        response.setCharacterEncoding("UTF-8");

        try {


            String idParam = request.getParameter("id");


            if (idParam == null || idParam.isEmpty()) {

                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

                response.getWriter().write(

                        """
                                {
                                    "success": false,
                                    "message": "Complaint ID is required"
                                }
                                """);

                return;
            }


            int complaintId = Integer.parseInt(idParam);


            String status = complaintDAO.getStatusById(complaintId);


            if (status == null) {

                response.setStatus(HttpServletResponse.SC_NOT_FOUND);

                response.getWriter().write(

                        """
                                {
                                    "success": false,
                                    "message": "Complaint not found"
                                }
                                """);

                return;
            }


            response.setStatus(HttpServletResponse.SC_OK);

            String jsonResponse =

                    """
                            {
                                "success": true,
                                "complaintId": %d,
                                "status": "%s"
                            }
                            """.formatted(

                            complaintId,

                            status);

            response.getWriter().write(jsonResponse);

        } catch (NumberFormatException e) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            response.getWriter().write(

                    """
                            {
                                "success": false,
                                "message": "Invalid complaint ID"
                            }
                            """);
        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            response.getWriter().write(

                    """
                            {
                                "success": false,
                                "message": "Internal server error"
                            }
                            """);
        }
    }
}