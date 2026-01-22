var contextPath = '/edura';
document.addEventListener("DOMContentLoaded", function() {
    document.querySelectorAll(".nav-link").forEach(link => {
        link.addEventListener("click", function(e) {
            e.preventDefault();
            let target = this.getAttribute("data-target");

            // Hide all sections inside main
            document.querySelectorAll("#mainContent > div").forEach(div => {
                div.style.display = "none";
            });

            // Show the clicked section
            document.getElementById(target).style.display = "block";
        });
    });
});




document.getElementById("changePasswordForm").addEventListener("submit", function (e) {
    e.preventDefault();  // 🚀 Prevent page reload

    var newPassword = document.getElementById("newPassword").value;
    var confirmPassword = document.getElementById("confirmPassword").value;
    var token = document.getElementById("token").value;

    if (newPassword !== confirmPassword) {
        document.getElementById("passwordError").innerText = "Passwords do not match!";
        return;
    } else {
        document.getElementById("passwordError").innerText = "";
    }

    var data = {
        newpassword: sha256(newPassword),
        confirmpassword: sha256(confirmPassword)
    };

    $.ajax({
        type: 'POST',
        url: contextPath+'/change-password',
        contentType: 'application/json',
        data: JSON.stringify(data),
        headers: {
            "Authorization": "Bearer " + token  // ✅ attach JWT token
        },
        success: function (response) {
            alert("✅ Password changed successfully!");
        },
        error: function (xhr, status, error) {
            if (xhr.status === 401) {
                $('#passwordError').text("Unauthorized: Invalid or expired token.");
            } else if (xhr.status === 400) {
                $('#passwordError').text("Invalid Request: " + xhr.responseText);
            } else {
                $('#passwordError').text("Something went wrong. Please try again.");
            }
        }
    });
});


function fetchCourseModules(courseId,price) {
    // Hide other sections
    document.querySelectorAll("#mainContent > div").forEach(div => {
        div.style.display = "none";
    });
    var token = document.getElementById("token").value;
    // Call backend API
    $.ajax({
        type: 'GET',
        headers: {
            "Authorization": "Bearer " + token  // ✅ attach JWT token
        },
        url: contextPath + '/fetch-course-module/' + courseId, // ✅ your API
        success: function(response) {
            $("#courseTitle").text(response.title);
            $("#courseDuration").text(response.duration);
			$("#courseId").val(courseId);
			$("#coursePrice").val(price);
            let modulesHtml = `<div class="accordion" id="modulesAccordion">`;

            response.modules.forEach((module, index) => {
                let collapseId = "collapse" + index;
                let headingId = "heading" + index;

                modulesHtml += `
                <div class="accordion-item">
                    <h2 class="accordion-header" id="${headingId}">
                        <button class="accordion-button collapsed" type="button" data-bs-toggle="collapse"
                                data-bs-target="#${collapseId}" aria-expanded="false" aria-controls="${collapseId}">
                            ${module.moduleName}
                        </button>
                    </h2>
                    <div id="${collapseId}" class="accordion-collapse collapse" aria-labelledby="${headingId}"
                         data-bs-parent="#modulesAccordion">
                        <div class="accordion-body">
                            <ul class="list-group">`;

                (module.subModules || []).forEach(sub => {
                    modulesHtml += `
                                <li class="list-group-item">
                                    <strong>${sub.subModuleName}</strong><br>
                                    <small>${sub.briefDesc}</small>
                                </li>`;
                });

                modulesHtml += `
                            </ul>
                        </div>
                    </div>
                </div>`;
            });

            modulesHtml += `</div>`;

            $("#modulesList").html(modulesHtml);

            // Show the section
            document.getElementById("courseModuleSection").style.display = "block";
        },
        error: function(xhr, status, error) {
            alert("❌ Could not load course details. Please try again.");
        }
    });
}

function backToCourses() {
    // Hide module section
    document.getElementById("courseModuleSection").style.display = "none";
    // Show courses section
    document.getElementById("coursesSection").style.display = "block";
}

$(document).on("click", ".readMoreBtn", function() {
    let courseId = $(this).data("id"); // safe, always string
    let price = $(this).data("price"); 
    fetchCourseModules(courseId,price);
});

function openPaymentModal() {
    // get values from hidden inputs
    let courseId = document.getElementById("courseId").value;
    let coursePrice = document.getElementById("coursePrice").value;

    // set modal values
    document.getElementById("paymentCourseId").innerText = courseId;
    document.getElementById("paymentAmount").innerText = "₹" + coursePrice;

    // open modal
    var paymentModal = new bootstrap.Modal(document.getElementById('paymentModal'));
    paymentModal.show();
}

function openPaymentModalDirect(courseId,coursePrice) {
    
    // set modal values
    document.getElementById("paymentCourseId").innerText = courseId;
    document.getElementById("paymentAmount").innerText = "₹" + coursePrice;

    // open modal
    var paymentModal = new bootstrap.Modal(document.getElementById('paymentModal'));
    paymentModal.show();
}


function submitPayment() {
    let courseId = document.getElementById("courseId").value;
    let coursePrice = document.getElementById("coursePrice").value;
    let formData = $("#paymentForm").serializeArray();
    
    let payload = {
        courseId: courseId,
        amount: coursePrice,
        paymentMethod: formData.find(x => x.name === "paymentMethod").value,
        txnRef: formData.find(x => x.name === "txnRef").value
    };

    console.log("Payment Data: ", payload);

    // Call API
    $.ajax({
        type: "POST",
        url: contextPath + "/make-payment",
        contentType: "application/json",
        data: JSON.stringify(payload),
        success: function(response) {
            alert("✅ Payment successful! Enrollment complete.");
			var paymentModal = new bootstrap.Modal(document.getElementById('paymentModal'));
			paymentModal.hide();
        },
        error: function(xhr) {
            alert("❌ Payment failed. Try again.");
        }
    });
}






document.getElementById("photoInput").addEventListener("change", function (event) {
    let file = event.target.files[0];
    if (file) {
        let reader = new FileReader();
        reader.onload = function (e) {
            document.getElementById("resumePhoto").src = e.target.result;
        };
        reader.readAsDataURL(file);
    }
})



function updateProfile() {
    var token = document.getElementById("token") ? document.getElementById("token").value : null;

    // Collect input values
    let profileData = {
        name: document.querySelector("[name='name']").value,
        email: document.querySelector("[name='email']").value,
        mobile: document.querySelector("[name='mobile']").value,
        userType: document.querySelector("[name='userType']") ? document.querySelector("[name='userType']").value : "",
        org: document.querySelector("[name='org']") ? document.querySelector("[name='org']").value : "",
        course: document.querySelector("[name='course']").value,
        stream: document.querySelector("[name='stream']").value,
        semester: document.querySelector("[name='semester']").value,
        photo: null // will set later if uploaded
    };

    // Handle photo as Base64
	let fileInput = document.getElementById("photoInput");

	 if (fileInput && fileInput.files.length > 0) {
	     let reader = new FileReader();
	     reader.onload = function(e) {
	         profileData.photo = e.target.result.split(",")[1]; // base64 only
	         sendProfile(profileData, token);
	     };
	     reader.readAsDataURL(fileInput.files[0]);  // async → triggers reader.onload
	 } else {
	     sendProfile(profileData, token);
	 }
}

// AJAX function
function sendProfile(profileData, token) {
    $.ajax({
        type: "POST",
        url: contextPath + "/profile/update-json",   // <-- JSON endpoint
        contentType: "application/json",
        data: JSON.stringify(profileData),
        headers: token ? { "Authorization": "Bearer " + token } : {},
        success: function(response) {
            alert("✅ Profile updated successfully!");
           
        },
        error: function(xhr) {
            alert("❌ Error: " + xhr.responseText);
        }
    });
}


function fetchCourseDetails(courseId){
	alert(courseId);
}




function openCourseProgressModal(courseId) {
    const token = document.getElementById("token").value;

    $.ajax({
        type: "GET",
        headers: {
            "Authorization": "Bearer " + token  // ✅ attach JWT token
        },
        url: contextPath + "/fetch-course-module/" + courseId,
        contentType: "application/json",
        success: function(response) {
			
			//alert(response.title);
            // Fill modal data
            $("#courseTitle").text(response.title);
            $("#courseDuration").text(response.duration);

            let modulesHtml = "";
            const completedCount = parseInt(response.moduleCompleted || 0);

            if (response.modules && response.modules.length > 0) {
                response.modules.forEach((m, idx) => {
                    // ✅ Add a completed badge if module is completed
                    const isCompleted = idx + 1 <= completedCount;
                    const badgeHtml = isCompleted
                        ? `<span class="badge bg-success ms-2"><i class="fa fa-check-circle me-1"></i>Completed</span>`
                        : `<span class="badge bg-secondary ms-2">Pending</span>`;

                    modulesHtml += `
                        <div class="card mb-3 border-0 shadow-sm">
                            <div class="card-header bg-info text-white fw-bold d-flex justify-content-between align-items-center">
                                <div>${idx + 1}. ${m.moduleName}</div>
                                ${badgeHtml}
                            </div>
                            <div class="card-body bg-white">
                    `;

                    if (m.subModules && m.subModules.length > 0) {
                        m.subModules.forEach((s) => {
                            modulesHtml += `
                                <div class="ps-3 border-start border-3 border-primary mb-2">
                                    <h6 class="fw-semibold text-primary mb-1">
                                        <i class="fa fa-angle-right me-1"></i>${s.subModuleName || "Untitled Submodule"}
                                    </h6>
                                    <p class="text-muted small mb-0">${s.briefDesc || ""}</p>
                                </div>
                            `;
                        });
                    } else {
                        modulesHtml += `<p class="text-muted mb-0">No submodules available.</p>`;
                    }

                    modulesHtml += `
                            </div>
                        </div>
                    `;
                });
            } else {
                modulesHtml = `<p class="text-muted">No modules found.</p>`;
            }

            $("#moduleList").html(modulesHtml);

            // show modal
            const modal = new bootstrap.Modal(document.getElementById("courseModuleModal"));
            modal.show();
        },
        error: function(xhr) {
            console.error("Error fetching modules:", xhr);
            alert("❌ Failed to fetch course modules.");
        }
    });
}

function formatTs(ts) {
  if (!ts) return "—";
  // Expecting ISO or epoch from API; adjust if needed
  const d = new Date(ts);
  if (isNaN(d.getTime())) return ts; // show as-is if not parseable
  return d.toLocaleString();
}

function openAssessmentModal(courseId) {
  const token = document.getElementById("token").value;

  // show modal immediately with spinner
  const modal = new bootstrap.Modal(document.getElementById("assessmentModal"));
  $("#asmSpinner").removeClass("d-none");
  $("#asmEmpty").addClass("d-none");
  $("#asmRows").empty();
  $("#asmCourseTitle").text(`#${courseId}`);
  modal.show();

  $.ajax({
    type: "GET",
    url: contextPath + "/assessment/summary/" + encodeURIComponent(courseId),
    headers: { "Authorization": "Bearer " + token },
    contentType: "application/json",
    success: function (resp) {
      $("#asmSpinner").addClass("d-none");

      // resp expected: { courseTitle, items: [ {assessmentId, courseName, assessmentNo, totalScore, obtainedScore, attemptOn, status} ] }
      if (!resp || !resp.items || resp.items.length === 0) {
        $("#asmEmpty").removeClass("d-none");
        $("#asmCourseTitle").text(resp?.courseTitle || `#${courseId}`);
        return;
      }

      $("#asmCourseTitle").text(resp.courseTitle || resp.items[0]?.courseName || `#${courseId}`);

      let rows = "";
      resp.items.forEach(r => {
        const done = (r.status || "").toLowerCase() === "done";
        const actionBtn = done
          ? `<button class="btn btn-sm btn-primary" onclick="viewScorecard(${r.assessmentId})">
               <i class="fa fa-file-alt me-1"></i>Scorecard
             </button>`
          : `<span class="text-muted small">—</span>`;
		  /* <td>${r.courseName || ""}</td>*/
        rows += `
          <tr>
          
            <td>${r.assessmentNo || ""}</td>
            <td>${r.totalScore ?? 0}</td>
            <td>${r.obtainedScore ?? 0}</td>
            <td>${formatTs(r.attemptOn)}</td>
            <td>
              ${done
                ? `<span class="badge bg-success">Done</span>`
                : `<span class="badge bg-warning text-dark">Due</span>`}
            </td>
            <td>${actionBtn}</td>
          </tr>`;
      });

      $("#asmRows").html(rows);
    },
    error: function (xhr) {
      $("#asmSpinner").addClass("d-none");
      $("#asmEmpty").removeClass("d-none").text("Failed to load assessments.");
      console.error("Assessment load error:", xhr);
    }
  });
}

// Scorecard action (adjust URL to your route)
function viewScorecard(assessmentId) {
  // Option A: open in new tab
  window.open(contextPath + "/assessment/scorecard/" + assessmentId, "_blank");
}

 
/*function proceedForTest(mcqId, courseId) {
	
	
    const token = document.getElementById("token").value;
    $.ajax({
        type: "GET",
        url: contextPath + "/assessment",
        headers: { "Authorization": "Bearer " + token },
        data: { mcqId: mcqId, courseId: courseId },
        success: function(response) {
            // If backend returns redirect path or HTML
            if (response.redirectUrl) {
                window.location.href = response.redirectUrl;
            } else {
                // Example: dynamically replace HTML content
                document.open();
                document.write(response);
                document.close();
            }
        },
        error: function(xhr) {
            console.error("❌ Assessment fetch failed:", xhr);
            alert("Session expired or unauthorized access.");
            if (xhr.status === 401) {
                window.location.href = contextPath + "/login";
            }
        }
    });
}
*/

function proceedForTest(mcqId, moduleNo) {
    // store parameters temporarily in DOM (or globally)
    window.pendingAssessment = { mcqId, moduleNo };
    
    // open consent modal
    const consentModal = new bootstrap.Modal(document.getElementById("assessmentConsentModal"));
    consentModal.show();
}

// when user confirms
document.addEventListener("DOMContentLoaded", function() {
    document.getElementById("confirmAssessmentBtn").addEventListener("click", function() {
        const { mcqId, moduleNo } = window.pendingAssessment;
        const token = document.getElementById("token").value;
        const consentModal = bootstrap.Modal.getInstance(document.getElementById("assessmentConsentModal"));
        consentModal.hide();

        $.ajax({
            type: "GET",
            url: contextPath + "/assessment",
            headers: { "Authorization": "Bearer " + token },
            data: { mcqId: mcqId, moduleNo: moduleNo },
            success: function(response) {
                if (response.redirectUrl) {
                    window.location.href = response.redirectUrl;
                } else {
                    document.open();
                    document.write(response);
                    document.close();
                }
            },
            error: function(xhr) {
                console.error("❌ Assessment fetch failed:", xhr);
                alert("Session expired or unauthorized access.");
                if (xhr.status === 401) {
                    window.location.href = contextPath + "/login";
                }
            }
        });
    });
});

function logout() {
    window.location.href = contextPath +"/login";
}

function togglePaymentFields() {
    const method = document.getElementById("paymentMethod").value;
    const txnField = document.getElementById("txnField");
    const voucherField = document.getElementById("voucherField");
    const paymentButton = document.getElementById("paymentButton");

    if (method === "Voucher") {
        // Show voucher input, hide transaction input
        txnField.classList.add("d-none");
        voucherField.classList.remove("d-none");

        // Change button text and function
        paymentButton.innerText = "Proceed with Voucher";
        paymentButton.setAttribute("onclick", "payThroughVoucher()");
    } else {
        // Show normal payment input, hide voucher field
        txnField.classList.remove("d-none");
        voucherField.classList.add("d-none");

        // Reset button text and function
        paymentButton.innerText = "Proceed";
        paymentButton.setAttribute("onclick", "submitPayment()");
    }
}

function submitPayment() {
    alert("💳 Processing normal payment...");
}

function payThroughVoucher() {
    const voucherCode = $("input[name='voucherCode']").val().trim();
    const courseId = $("#paymentCourseId").text().trim();
    const token = document.getElementById("token").value;

    if (!voucherCode) {
        alert("⚠️ Please enter your voucher code.");
        return;
    }

    const voucherData = {
        voucherCode: voucherCode,
        courseId: courseId,
    };

    $.ajax({
        type: "POST",
        url: contextPath + "/voucher-redeem", // ✅ backend endpoint
        contentType: "application/json",
        data: JSON.stringify(voucherData),
        headers: token ? { "Authorization": "Bearer " + token } : {},
        success: function(response) {
            if (response.status === "SUCCESS") {
				alert('✅ '+response.message);
				const modalEl = document.getElementById("paymentModal");
				const modalInstance = bootstrap.Modal.getInstance(modalEl) || new bootstrap.Modal(modalEl);
				modalInstance.hide();

				// ✅ Optional: reset fields after closing
				$("#paymentForm")[0].reset();
				
				$("#voucherField").addClass("d-none");
				$("#txnField").removeClass("d-none");
				$("#paymentButton").text("Proceed").attr("onclick", "submitPayment()");
            } else {
                alert("❌ " + response.message);
            }
        },
		
		
        error: function(xhr) {
            alert("🚫 Error: " + xhr.responseText);
			// ✅ Optional: reset fields after closing
						$("#paymentForm")[0].reset();
						$("#voucherField").addClass("d-none");
						$("#txnField").removeClass("d-none");
						$("#paymentButton").text("Proceed").attr("onclick", "submitPayment()");
        }
    });
}

function filterCourses() {
    const selectedType = document.getElementById("courseTypeFilter").value;
    const cards = document.querySelectorAll(".course-card");

    cards.forEach(card => {
        const type = card.getAttribute("data-course-type");

        if (!selectedType || type === selectedType) {
            card.style.display = "block";
        } else {
            card.style.display = "none";
        }
    });
}

function openCertificateModal(name, courseTitle){
  document.getElementById("certName").innerText = name || "Student Name";
  document.getElementById("certCourseTitle").innerText = courseTitle || "Course Title";

  const modal = new bootstrap.Modal(document.getElementById('certificateModal'));
  modal.show();
}




function downloadCertificateAsImage() {
  const certElement = document.getElementById("printCertificate");

  html2canvas(certElement, {
    scale: 3,          // higher = better quality
    useCORS: true,
    backgroundColor: "#ffffff"
  }).then(canvas => {
    const imageData = canvas.toDataURL("image/jpeg", 0.95);

    const link = document.createElement("a");
    link.href = imageData;
    link.download = "Certificate.jpg";
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  });
}