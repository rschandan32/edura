var contextPath = '/edura';


document.querySelectorAll('.nav-link').forEach(link => {
     link.addEventListener('click', function () {
         // Hide all sections
         document.querySelectorAll('.submenu-section').forEach(sec => sec.classList.add('d-none'));

         // Remove active from all links
         document.querySelectorAll('.nav-link').forEach(nav => nav.classList.remove('active'));

         // Show target
         const targetId = this.getAttribute('data-target');
         document.getElementById(targetId).classList.remove('d-none');

         // Highlight selected
         this.classList.add('active');
     });
 });


/*Add Course Module JS*/

 let moduleIndex = 0;
 
 function markInvalid(input) {
   if (!input) return;
   input.classList.add('is-invalid');
 }

 function clearInvalid(input) {
   if (!input) return;
   input.classList.remove('is-invalid');
 }
 
 function validateLastModule() {
   const lastModule = document.querySelector(".module-item:last-of-type");
   if (!lastModule) return true; // nothing to validate before first add

   let ok = true;

   const nameEl = lastModule.querySelector(".module-name");
   const durationEl = lastModule.querySelector(".module-duration");

   // Clear old errors
   clearInvalid(nameEl);
   clearInvalid(durationEl);

   // Validate module name & duration
   if (!nameEl.value.trim()) { markInvalid(nameEl); ok = false; }
   if (!durationEl.value.trim()) { markInvalid(durationEl); ok = false; }

   // Validate existing submodules (if any)
   const subs = lastModule.querySelectorAll(".submodule-item");
   subs.forEach(sub => {
     const t = sub.querySelector(".submodule-title");
     const d = sub.querySelector(".submodule-description");
     clearInvalid(t); clearInvalid(d);
     if (!t.value.trim()) { markInvalid(t); ok = false; }
     if (!d.value.trim()) { markInvalid(d); ok = false; }
   });

   // Focus first invalid field & scroll into view
   if (!ok) {
     const firstInvalid = lastModule.querySelector(".is-invalid");
     if (firstInvalid) firstInvalid.focus();
     lastModule.scrollIntoView({ behavior: "smooth", block: "center" });
   }
   return ok;
 }

/* function addModule() {
     const container = document.getElementById("modulesContainer");

     const moduleDiv = document.createElement("div");
     moduleDiv.classList.add("module-item", "border", "p-3", "mt-3", "rounded");
     moduleDiv.setAttribute("data-index", moduleIndex);

     moduleDiv.innerHTML = `
         <h6>Module ${moduleIndex + 1}</h6>
         <label class="form-label">Module Name</label>
         <input type="text" class="form-control mb-2 module-name">

         <label class="form-label">Duration</label>
         <input type="text" class="form-control mb-2 module-duration">

         <div class="submodules-container"></div>
         <button type="button" class="btn btn-sm btn-outline-primary mt-2" onclick="addSubmodule(${moduleIndex})">+ Add Submodule</button>
     `;

     container.appendChild(moduleDiv);
     moduleIndex++;
 }*/
 
 function addModule() {
   // ✅ Block adding a new module if the current one isn’t complete
   if (!validateLastModule()) {
     alert("Please complete the current module before adding another.");
     return;
   }

   const container = document.getElementById("modulesContainer");

   const moduleDiv = document.createElement("div");
   moduleDiv.classList.add("module-item", "border", "p-3", "mt-3", "rounded");
   moduleDiv.setAttribute("data-index", moduleIndex);

   moduleDiv.innerHTML = `
     <h6>Module ${moduleIndex + 1}</h6>

     <label class="form-label">Module Name</label>
     <input type="text" class="form-control mb-2 module-name" placeholder="e.g., HTML Basics">

     <label class="form-label">Duration</label>
     <input type="text" class="form-control mb-2 module-duration" placeholder="e.g., 2 weeks">

     <div class="submodules-container"></div>
     <button type="button" class="btn btn-sm btn-outline-primary mt-2" onclick="addSubmodule(${moduleIndex})">+ Add Submodule</button>
   `;

   container.appendChild(moduleDiv);
   moduleIndex++;

   // Optionally auto-add the first submodule skeleton
   addSubmodule(parseInt(moduleDiv.getAttribute("data-index"), 10));
 }
 
 
 function validateLastSubmodule(moduleIdx) {
   const subContainer = document.querySelector(`.module-item[data-index='${moduleIdx}'] .submodules-container`);
   if (!subContainer) return true;
   const lastSub = subContainer.querySelector(".submodule-item:last-of-type");
   if (!lastSub) return true;

   let ok = true;
   const t = lastSub.querySelector(".submodule-title");
   const d = lastSub.querySelector(".submodule-description");
   clearInvalid(t); clearInvalid(d);
   if (!t.value.trim()) { markInvalid(t); ok = false; }
   if (!d.value.trim()) { markInvalid(d); ok = false; }

   if (!ok) {
     const firstInvalid = lastSub.querySelector(".is-invalid");
     if (firstInvalid) firstInvalid.focus();
     lastSub.scrollIntoView({ behavior: "smooth", block: "center" });
   }
   return ok;
 }

/* function addSubmodule(moduleIdx) {
     const moduleDiv = document.querySelector(`.module-item[data-index='${moduleIdx}'] .submodules-container`);
     const subDiv = document.createElement("div");
     subDiv.classList.add("submodule-item", "border", "p-2", "mt-2", "rounded");

     subDiv.innerHTML = `
         <label class="form-label">Submodule Title</label>
         <input type="text" class="form-control mb-2 submodule-title">

         <label class="form-label">Description</label>
         <textarea class="form-control submodule-description"></textarea>
     `;

     moduleDiv.appendChild(subDiv);
 }*/
 
 function addSubmodule(moduleIdx) {
   // ✅ Block adding a new submodule if the previous submodule isn’t complete
   if (!validateLastSubmodule(moduleIdx)) {
     alert("Please complete the current submodule before adding another.");
     return;
   }

   const moduleDiv = document.querySelector(`.module-item[data-index='${moduleIdx}'] .submodules-container`);
   const subDiv = document.createElement("div");
   subDiv.classList.add("submodule-item", "border", "p-2", "mt-2", "rounded");

   subDiv.innerHTML = `
     <label class="form-label">Submodule Title</label>
     <input type="text" class="form-control mb-2 submodule-title" placeholder="e.g., Tags & Elements">

     <label class="form-label">Description</label>
     <textarea class="form-control submodule-description" placeholder="Brief description..."></textarea>
   `;

   moduleDiv.appendChild(subDiv);
 }

 function collectModules() {
     const modules = [];

     document.querySelectorAll(".module-item").forEach(moduleDiv => {
         const module = {
             moduleName: moduleDiv.querySelector(".module-name").value,
             duration: moduleDiv.querySelector(".module-duration").value,
             subModules: []
         };

         moduleDiv.querySelectorAll(".submodule-item").forEach(subDiv => {
             module.subModules.push({
                 subModuleName: subDiv.querySelector(".submodule-title").value,
                 briefDesc: subDiv.querySelector(".submodule-description").value
             });
         });

         modules.push(module);
     });

     return JSON.stringify(modules);
 }

 // AJAX Submit
 document.getElementById("createCourseForm").addEventListener("submit", function (e) {
     e.preventDefault();
	 
	 if (!validateAllModulesBeforeSave()) {
	      return;   // ❌ STOP SAVE
	  }
	 
	 var token = document.getElementById("token").value;
     var data = {
		 programType: document.getElementById("programType").value,
         title: document.getElementById("courseTitle").value,
         instructor: document.getElementById("courseInstructor").value,
         price: document.getElementById("coursePrice").value,
         duration: document.getElementById("courseDuration").value,
         batch_size: document.getElementById("batchSize").value,
         image_path: document.getElementById("courseImage").value,
		 course_startdate: document.getElementById("course_startdate").value,
         modulesJson: collectModules()
     };

     $.ajax({
         type: 'POST',
          url: contextPath+'/save-course-details',
         contentType: 'application/json',
         data: JSON.stringify(data),
		 headers: {
		           "Authorization": "Bearer " + token  // ✅ attach JWT token
		       },
         success: function (response) {
             alert("✅ Course saved successfully!");
             $("#createCourseForm")[0].reset();
             $("#modulesContainer").empty();
             moduleIndex = 0;
         },
         error: function (xhr) {
             alert("❌ Error: " + xhr.responseText);
         }
     });
 });

 
 function validateAllModulesBeforeSave() {
     const modules = document.querySelectorAll(".module-item");

     // 1️⃣ Check: At least one module must exist
     if (modules.length === 0) {
         alert("⚠ At least one module is required to create a program.");
         return false;
     }

     let firstInvalidField = null;

     modules.forEach(mod => {
         const name = mod.querySelector(".module-name");
         const duration = mod.querySelector(".module-duration");

         // reset styles
         name.classList.remove("is-invalid");
         duration.classList.remove("is-invalid");

         // 2️⃣ Check module name
         if (!name.value.trim()) {
             name.classList.add("is-invalid");
             if (!firstInvalidField) firstInvalidField = name;
         }

         // 3️⃣ Check module duration
         if (!duration.value.trim()) {
             duration.classList.add("is-invalid");
             if (!firstInvalidField) firstInvalidField = duration;
         }

         // 4️⃣ Check submodules
         mod.querySelectorAll(".submodule-item").forEach(sub => {
             const t = sub.querySelector(".submodule-title");
             const d = sub.querySelector(".submodule-description");

             t.classList.remove("is-invalid");
             d.classList.remove("is-invalid");

             if (!t.value.trim()) {
                 t.classList.add("is-invalid");
                 if (!firstInvalidField) firstInvalidField = t;
             }
             if (!d.value.trim()) {
                 d.classList.add("is-invalid");
                 if (!firstInvalidField) firstInvalidField = d;
             }
         });
     });

     // If invalid → scroll + focus + block submit
     if (firstInvalidField) {
         firstInvalidField.focus();
         firstInvalidField.scrollIntoView({ behavior: "smooth", block: "center" });
         alert("⚠ Please fill all module and submodule details before saving.");
         return false;
     }

     return true; // All good
 }

 function toggleUserForm() {
     let selected = document.getElementById("userType").value;
     document.querySelectorAll(".user-form").forEach(form => form.classList.add("d-none"));

     if (selected === "TPA") document.getElementById("tpaForm").classList.remove("d-none");
     else if (selected === "RECRUITER") document.getElementById("recruiterForm").classList.remove("d-none");
     else if (selected === "INDIVIDUAL") document.getElementById("individualForm").classList.remove("d-none");
 }

 // Add multiple Associated Users (for TPA)
 function addAssociatedUser() {
     let container = document.getElementById("associatedUsers");
     let index = container.children.length + 1;

     let div = document.createElement("div");
     div.classList.add("border", "p-3", "mb-2", "bg-light", "rounded");

     div.innerHTML = `
         <h6>Associated User ${index}</h6>
         <div class="row g-2">
             <div class="col-md-3">
                 <input type="text" name="associatedUsers[${index}].studentName" class="form-control" placeholder="Student Name">
             </div>
             <div class="col-md-3">
                 <input type="email" name="associatedUsers[${index}].email" class="form-control" placeholder="Email Id">
             </div>
             <div class="col-md-2">
                 <input type="text" name="associatedUsers[${index}].course" class="form-control" placeholder="Course">
             </div>
             <div class="col-md-2">
                 <input type="text" name="associatedUsers[${index}].stream" class="form-control" placeholder="Stream">
             </div>
             <div class="col-md-2">
                 <input type="text" name="associatedUsers[${index}].semester" class="form-control" placeholder="Semester">
             </div>
         </div>
     `;
     container.appendChild(div);
 }


 
 document.getElementById("createUserForm").addEventListener("submit", function (e) {
     e.preventDefault();
     var token = document.getElementById("token").value;

     // Collect form data
     const formData = new FormData(this);
     let data = {};

     formData.forEach((value, key) => {
         // Handle array fields like associatedUsers[0].studentName
         if (key.includes("[")) {
             let match = key.match(/(.+)\[(\d+)\]\.(.+)/);
             if (match) {
                 let arrName = match[1];
                 let index = match[2];
                 let field = match[3];
                 if (!data[arrName]) data[arrName] = [];
                 if (!data[arrName][index]) data[arrName][index] = {};
                 data[arrName][index][field] = value;
             }
         } else {
             data[key] = value;
         }
     });

     $.ajax({
         type: "POST",
         url: contextPath + "/admin/save-user",
         contentType: "application/json",
         data: JSON.stringify(data),
         headers: {
             "Authorization": "Bearer " + token
         },
         success: function (response) {
             alert("✅ User saved successfully!");
             $("#createUserForm")[0].reset();
             $("#associatedUsers").empty(); // clear dynamic users
         },
         error: function (xhr) {
             alert("❌ Error: " + xhr.responseText);
         }
     });
 });


 document.getElementById("uploadBulkUserForm").addEventListener("submit", function (e) {
     e.preventDefault();
     var token = document.getElementById("token").value;

     let fileInput = document.getElementById("csvFile");
     if (fileInput.files.length === 0) {
         alert("⚠️ Please select a CSV file.");
         return;
     }

     let file = fileInput.files[0];
     let reader = new FileReader();

     reader.onload = function (event) {
         let csvData = event.target.result;
         let lines = csvData.split("\n").map(line => line.trim()).filter(line => line.length > 0);

         // First row = header
         let headers = lines[0].split(",").map(h => h.trim());

         let users = [];
         lines.slice(1).forEach(line => {
             let cols = line.split(",");
             let user = {
                 userName: cols[0]?.trim(),
                 mobileNumber: cols[1]?.trim(),
                 email: cols[2]?.trim(),
                 course: cols[3]?.trim(),
                 stream: cols[4]?.trim(),
                 semester: cols[5]?.trim()
             };
             users.push(user);
         });

         // AJAX call
         $.ajax({
             type: "POST",
             url: contextPath + "/users/upload-csv",
             contentType: "application/json",
             data: JSON.stringify(users),
             headers: {
                 "Authorization": "Bearer " + token
             },
             success: function (response) {
				alert(JSON.stringify(response));
                 alert("✅ Users uploaded successfully!");
                 $("#uploadBulkUserForm")[0].reset();  // clear form
             },
             error: function (xhr) {
                 alert("❌ Error: " + xhr.responseText);
             }
         });
     };

     reader.readAsText(file);
 });
 
 
 /* ================= MCQ CSV UPLOAD (uploadQuestionsForm) ================= */
 // ---- MCQ CSV Upload (similar to Users CSV flow) ----
 document.getElementById("uploadQuestionsForm")?.addEventListener("submit", function (e) {
   e.preventDefault();
alert(111);
   const token = document.getElementById("token")?.value || "";
   const courseId = document.getElementById("courseDropdownMCQ")?.value || "";
   const moduleNo=document.getElementById("moduleDropdownMCQ")?.value || "";
   const fileInput = document.getElementById("mcqCsv");

   if (!courseId) { alert("⚠️ Please select a course."); return; }
   if (!moduleNo) { alert("⚠️ Please select a module."); return; }
   if (!fileInput || fileInput.files.length === 0) { alert("⚠️ Please select a CSV file."); return; }

   const file = fileInput.files[0];
   const reader = new FileReader();

   reader.onload = function (event) {
     try {
       const csv = (event.target.result || "").trim();
       const lines = csv.split(/\r?\n/).map(l => l.trim()).filter(Boolean);

       if (!lines.length) { alert("❌ CSV is empty."); return; }

       // Expected header
       const expected = ["question_text","option_a","option_b","option_c","option_d","correct_answer"];
       const header = lines[0].split(",").map(h => h.trim().toLowerCase());

       const validHeader = expected.every((h,i) => (header[i] || "") === h);
       if (!validHeader) {
         alert("❌ Invalid header.\nExpected: " + expected.join(","));
         return;
       }

       const rows = [];
       const errors = [];

       // NOTE: This split(',') is basic. If you expect quoted commas, consider Papa Parse.
       for (let i = 1; i < lines.length; i++) {
         const cols = lines[i].split(",");
         if (!cols || cols.length < 6) continue;

         const q = {
           questionText: (cols[0] || "").trim(),
           optionA:      (cols[1] || "").trim(),
           optionB:      (cols[2] || "").trim(),
           optionC:      (cols[3] || "").trim(),
           optionD:      (cols[4] || "").trim(),
           correctAnswer:(cols[5] || "").trim().toUpperCase(),
           mcqsetId:     courseId+"_"+moduleNo  // ← course_id_serial_no from dropdown
         };

         // Client-side validations to match DB constraints
         if (!q.questionText) errors.push(`Row ${i+1}: question_text is required`);
         if (!q.optionA || !q.optionB || !q.optionC || !q.optionD) {
           errors.push(`Row ${i+1}: all options (A–D) are required`);
         }
         if (!["A","B","C","D"].includes(q.correctAnswer)) {
           errors.push(`Row ${i+1}: correct_answer must be A/B/C/D`);
         }
         if (q.questionText.length > 500) errors.push(`Row ${i+1}: question_text > 500 chars`);
         ["optionA","optionB","optionC","optionD"].forEach(k => {
           if ((q[k] || "").length > 200) errors.push(`Row ${i+1}: ${k} > 200 chars`);
         });

         rows.push(q);
       }

       if (!rows.length) { alert("❌ No valid rows found."); return; }

       if (errors.length) {
         const preview = errors.slice(0, 10).join("\n");
         const go = confirm(`⚠️ Found ${errors.length} issue(s):\n\n${preview}${errors.length>10?`\n…and more.`:""}\n\nProceed anyway?`);
         if (!go) return;
       }

       $.ajax({
         type: "POST",
         url: contextPath + "/questions/upload-csv",
         contentType: "application/json",
         data: JSON.stringify(rows),
         headers: { "Authorization": "Bearer " + token },
         success: function (res) {
           const inserted = res?.inserted ?? rows.length;
           alert("✅ MCQs uploaded successfully! Inserted: " + inserted);
           $("#uploadQuestionsForm")[0].reset();
         },
         error: function (xhr) {
           alert("❌ MCQ upload failed: " + (xhr.responseText || xhr.status));
         }
       });
     } catch (err) {
       console.error(err);
       alert("❌ Unable to parse CSV.");
     }
   };

   reader.readAsText(file);
 });

 
 //===============END UPLOAD MCQ CSV==============================


 $("#voucherForm").on("submit", function (e) {
     e.preventDefault();

     const token = $("#token").val();
     const data = {
         courseId: $("#courseId").val(),
         amount: $("#amount").val(),
         issuedTo: $("#issuedTo").val(),
         paymentMode: $("#paymentMode").val()
     };

	// alert(JSON.stringify(data));
     $.ajax({
         type: "POST",
         url: contextPath + "/save-voucher",
         contentType: "application/json",
         data: JSON.stringify(data),
         headers: {
             "Authorization": "Bearer " + token
         },
         success: function (response) {
			
			const voucherCode = response.message;
			$("#voucherEmptyRow").remove();

			 // Calculate next serial no based on current rows
			 const nextIndex = $("#voucherTbody tr").length + 1;

			 // Issued on: take from response if available else current datetime
			 const issuedOn = response?.issuedOn || formatNowIST();

			 // Append row
			 const newRow = `
			   <tr>
			     <td>${nextIndex}</td>
			     <td>${escapeHtml(voucherCode)}</td>
			     <td>${escapeHtml(data.courseId)}</td>
			     <td>${escapeHtml(data.amount)}</td>
			     <td>${escapeHtml(data.issuedTo)}</td>
			     <td>${escapeHtml(data.paymentMode)}</td>
			     <td>${escapeHtml(issuedOn)}</td>
			   </tr>
			 `;

			 $("#voucherTbody").prepend(newRow); // ✅ show latest on top
			
			if (confirm("✅ Voucher Issued Successfully!\n\nVoucher Code: " + voucherCode + "\n\nClick OK to copy this code.")) {
			      navigator.clipboard.writeText(voucherCode);
			      alert("📋 Code copied to clipboard: " + voucherCode);
			  }
			  
			  
            $("#voucherForm")[0].reset();
         },
         error: function (xhr) {
             console.error("❌ Voucher issue failed:", xhr);
             $("#voucherMessage")
                 .removeClass("d-none alert-success")
                 .addClass("alert-danger")
                 .text("Error: " + (xhr.responseText || "Unable to issue voucher"));
             if (xhr.status === 401) {
                 alert("⚠️ Session expired! Please log in again.");
                 window.location.href = contextPath + "/login";
             }
         }
     });
 });

 
 /* course Progress update */
 function fetchCourseProgress(courseId) {
     const token = $("#token").val();

     $.ajax({
         url: contextPath + "/fetch-course-progress/" + courseId,
         type: "GET",
         headers: { "Authorization": "Bearer " + token },
         success: function (data) {
             console.log("✅ Data:", data);

             if (!data || !data.modules) {
                 $("#modulesContainerModal").html("<div class='text-danger'>No modules found OR Course not Started yet</div>");
                 $("#courseProgressModal").modal("show");
                 return;
             }

             const modules = typeof data.modules === "string"
                 ? JSON.parse(data.modules.replace(/\\/g, ""))
                 : data.modules;

             let html = `<h6 class='fw-bold mb-3'>Course Modules</h6>`;
             modules.forEach((m, i) => {
                 const checked = i < (data.milestoneCompleted || 0) ? "checked" : "";
                 html += `
                     <div class='form-check mb-2'>
                         <input class='form-check-input' type='checkbox' id='mod${i}' ${checked}>
                         <label class='form-check-label fw-semibold' for='mod${i}'>
                             ${i + 1}. ${m.moduleName}
                         </label>
                     </div>
                 `;

                 // ✅ Show submodules (if any)
                 if (m.subModules && m.subModules.length > 0) {
                     html += `<ul class='ms-4 text-muted small'>`;
                     m.subModules.forEach(sub => {
                         html += `<li>📘 ${sub.subModuleName} — <em>${sub.briefDesc}</em></li>`;
                     });
                     html += `</ul>`;
                 }
             });

             $("#modulesContainerModal").html(html);

             // ✅ Open the modal
             const modal = new bootstrap.Modal(document.getElementById("courseProgressModal"));
             modal.show();
         },
         error: function (xhr) {
             console.error("❌ Error fetching progress:", xhr);
             alert("Failed to fetch course progress.");
         }
     });
 }



 // When dropdown changes
 $("#courseDropdown").on("change", function () {
     const courseId = $(this).val();
	// alert(courseId);
     if (courseId!=null){
		fetchCourseProgress(courseId);
	 } 
 });

 // ✅ Save updated completion
 function saveCourseProgress() {
     const courseId = $("#courseDropdown").val();
     const token = $("#token").val();

     // Count how many checkboxes are checked inside the modal
     const completedCount = $("#modulesContainerModal input[type='checkbox']:checked").length;

	 // Course completed checkbox
	    const courseCompleted =$("#courseCompletedCheckbox").is(":checked") ? "Y" : "N";
     const payload = {
         courseId: courseId,
         milestoneCompleted: completedCount,
		 isCourseCompleted:courseCompleted
     };

     console.log("📤 Saving Progress:", payload);

     $.ajax({
         url: contextPath + "/update-course-progress",
         type: "POST",
         contentType: "application/json",
         headers: { "Authorization": "Bearer " + token },
         data: JSON.stringify(payload),
         success: function (res) {
             console.log("✅ Progress Update Response:", res);

             // Close modal if Bootstrap 5 modal
             const modal = bootstrap.Modal.getInstance(document.getElementById("courseProgressModal"));
             if (modal) modal.hide();

             // Show friendly confirmation

			 Swal.fire({
			     title: "Progress Updated!",
			     html: `
			       <b>Modules Completed:</b> ${res.updatedModules || completedCount}<br>
			       <b>Course Status:</b> ${courseCompleted === "Y" ? "Completed ✅" : "In Progress ⏳"}
			     `,
			     icon: "success",
			     confirmButtonText: "OK"
			 });
         },
         error: function (xhr) {
             console.error("❌ Error updating course progress:", xhr);
             Swal.fire({
                 title: "Update Failed",
                 text: "Failed to update course progress. Please try again.",
                 icon: "error",
                 confirmButtonText: "Close"
             });
         }
     });
 }

 function logout() {
     window.location.href = contextPath +"/login";
 }

 function deactivateCourse(courseId) {

     if (!confirm("Are you sure you want to delete this course?")) {
         return; // ❌ User clicked Cancel — stop here
     }

     // ✅ User clicked OK — make AJAX call
	 const token = $("#token").val();
     $.ajax({
         url: contextPath +"/deactivate-course/" + courseId,
         type: "POST",
		 headers: { "Authorization": "Bearer " + token },
         success: function (response) {
             alert("Course deactivated successfully!");
             location.reload();
         },
         error: function (xhr) {
             alert("Failed to deactivate the course. Please try again.");
         }
     });
 }
 
 
 
 
 
 function deleteCoursePermanently(courseId) {

     if (!confirm("Are you sure you want to delete this course Permanently?")) {
         return; // ❌ User clicked Cancel — stop here
     }

     // ✅ User clicked OK — make AJAX call
  const token = $("#token").val();
     $.ajax({
         url: contextPath +"/delete-course/" + courseId,
         type: "POST",
 	 headers: { "Authorization": "Bearer " + token },
         success: function (response) {
             alert("delete course Permanently successfully!");
             location.reload();
         },
         error: function (xhr) {
             alert("Failed to delete course Permanently. Please try again.");
         }
     });
 }
 
 // When Course changes, fetch its modules and populate module dropdown
 $("#courseDropdownMCQ").on("change", function () {
   const courseId = $(this).val();
   alert(courseId);
   const token = $("#token").val();
   const $module = $("#moduleDropdownMCQ");

   // Reset module dropdown
   $module.html('<option value="">-- Select Module --</option>').prop("disabled", true);

   if (!courseId) return;

   $.ajax({
     url: contextPath + "/courses/" + encodeURIComponent(courseId) + "/modules",
     type: "GET",
     headers: { "Authorization": "Bearer " + token },
     success: function (list) {
       // list = [{moduleNumber:1,moduleName:"HTML Basics"}, ...]
       if (Array.isArray(list) && list.length) {
         list.forEach(m => {
           const txt = `${m.moduleNumber} — ${m.moduleName}`;
           // value can be moduleNumber; if you prefer moduleName, swap as needed
           $module.append(new Option(txt, m.moduleNumber));
         });
         $module.prop("disabled", false);
       } else {
         $module.append(new Option("No modules found", "")).prop("disabled", true);
       }
     },
     error: function (xhr) {
       console.error("Failed to fetch modules", xhr);
       alert("Unable to load modules for the selected course.");
     }
   });
 });

//assCourseId
// When Course changes, fetch its modules and populate module dropdown
$("#assCourseId").on("change", function () {
  const courseId = $(this).val();
  alert(courseId);
  const token = $("#token").val();
  const $module = $("#assessmentNo");

  // Reset module dropdown
  $module.html('<option value="">-- Select Module --</option>').prop("disabled", true);

  if (!courseId) return;

  $.ajax({
    url: contextPath + "/assesment/" + encodeURIComponent(courseId) + "/modules",
    type: "GET",
    headers: { "Authorization": "Bearer " + token },
    success: function (list) {
      // list = [{moduleNumber:1,moduleName:"HTML Basics"}, ...]
      if (Array.isArray(list) && list.length) {
        list.forEach(m => {
          const txt = `${m.moduleNumber} — ${m.moduleName}`;
          // value can be moduleNumber; if you prefer moduleName, swap as needed
          $module.append(new Option(txt, m.moduleNumber));
        });
        $module.prop("disabled", false);
      } else {
        $module.append(new Option("No modules found", "")).prop("disabled", true);
      }
    },
    error: function (xhr) {
      console.error("Failed to fetch modules", xhr);
      alert("Unable to load modules for the selected course.");
    }
  });
});


function assignAssessment() {

    const assCourseId = $("#assCourseId").val();
    const assessmentNo = $("#assessmentNo").val();

	alert(assCourseId+"------------"+assessmentNo);
    if (!assCourseId || !assessmentNo) {
        alert("Please select both Course and Assessment No.");
        return;
    }

    if (!confirm("Are you sure you want to assign this assessment?")) {
        return; // ❌ User cancelled
    }

	const payload = {
		assCourseId: assCourseId,
	    assessmentNo: assessmentNo
	    };
	
    const token = $("#token").val(); // if you use JWT token

    $.ajax({
        url: contextPath + "/assign",
		type: "POST",
		contentType: "application/json",
		headers: { "Authorization": "Bearer " + token },
		data: JSON.stringify(payload),
        success: function (response) {
            alert("Assessment assigned successfully!");
            console.log(response);
        },
        error: function (xhr) {
            console.error(xhr);
            alert("Failed to assign assessment. Please try again.");
        }
    });

}


/* =========================
   EDIT COURSE MODULES (MODAL)
   openEditModules(courseId, title, startDate)
   Fetch:  GET  /fetch-course-progress/{courseId}
   Update: POST /courses/{courseId}/modules/update   (separate API)
   ========================= */

let currentEditCourseId = null;

// ✅ Call this from button: openEditModules('${v.courseId}','${v.title}','${v.startDate}')
function openEditModules(courseId, title, startDate) {
  currentEditCourseId = courseId;

  // Set modal header info (add these elements in modal header/body)
  $("#editCourseTitle").text(title || "");
  $("#editCourseStartDate").text(startDate || "");

  // Clear old UI
  $("#editModulesContainer").html(`<div class="text-muted">Loading modules...</div>`);

  const token = $("#token").val();

  $.ajax({
    url: contextPath + "/fetch-course-progress/" + encodeURIComponent(courseId),
    type: "GET",
    headers: { "Authorization": "Bearer " + token },
    success: function (data) {
      const modules = normalizeModulesFromProgress(data);

      if (!modules.length) {
        $("#editModulesContainer").html(`<div class="text-danger">No modules found for this course.</div>`);
      } else {
        renderEditableModules(modules);
      }

      // Open modal
      const modal = new bootstrap.Modal(document.getElementById("editCourseModulesModal"));
      modal.show();
    },
    error: function (xhr) {
      console.error(xhr);
      $("#editModulesContainer").html(`<div class="text-danger">Failed to load modules.</div>`);
      alert("❌ Failed to fetch course modules: " + (xhr.responseText || xhr.status));
    }
  });
}

/* --------- Parse modules coming from /fetch-course-progress/{courseId} --------- */
function normalizeModulesFromProgress(data) {
  if (!data) return [];

  let modules = data.modules;

  if (typeof modules === "string") {
    try {
      modules = JSON.parse(modules.replace(/\\/g, ""));
    } catch (e) {
      console.error("modules parse failed", e, modules);
      modules = [];
    }
  }

  if (!Array.isArray(modules)) modules = [];

  return modules.map(m => ({
    moduleName: m.moduleName || "",
    duration: m.duration || "",
    subModules: Array.isArray(m.subModules)
      ? m.subModules.map(s => ({
          subModuleName: s.subModuleName || "",
          briefDesc: s.briefDesc || ""
        }))
      : []
  }));
}

/* --------- Render editable modules into modal --------- */
function renderEditableModules(modules) {
  let html = "";

  modules.forEach((m, i) => {
    html += `
      <div class="border rounded p-3 mb-3 module-edit-item" data-index="${i}">
        <div class="d-flex justify-content-between align-items-center mb-2">
          <h6 class="mb-0">Module ${i + 1}</h6>
          <button class="btn btn-sm btn-outline-danger" type="button" onclick="removeEditModule(${i})">
            <i class="fa fa-trash"></i>
          </button>
        </div>

        <label class="form-label">Module Name</label>
        <input type="text" class="form-control mb-2 module-name" value="${escapeHtml(m.moduleName)}">

        <label class="form-label">Duration</label>
        <input type="text" class="form-control mb-2 module-duration" value="${escapeHtml(m.duration)}">

        <div class="submodules-container">
          ${(m.subModules || []).map((s, j) => `
            <div class="border rounded p-2 mb-2 submodule-edit-item" data-subindex="${j}">
              <div class="d-flex justify-content-between align-items-center mb-1">
                <small class="text-muted">Submodule ${j + 1}</small>
                <button class="btn btn-sm btn-outline-danger" type="button" onclick="removeEditSubmodule(this)">
                  <i class="fa fa-times"></i>
                </button>
              </div>

              <label class="form-label mb-1">Submodule Title</label>
              <input type="text" class="form-control mb-2 submodule-title" value="${escapeHtml(s.subModuleName)}">

              <label class="form-label mb-1">Description</label>
              <textarea class="form-control submodule-description" rows="2">${escapeHtml(s.briefDesc)}</textarea>
            </div>
          `).join("")}
        </div>

        <button class="btn btn-sm btn-outline-primary mt-2" type="button" onclick="addEditSubmodule(${i})">
          + Add Submodule
        </button>
      </div>
    `;
  });

  html += `
    <button class="btn btn-sm btn-secondary" type="button" onclick="addEditModule()">
      + Add Module
    </button>
  `;

  $("#editModulesContainer").html(html);
}

/* --------- Add/remove in modal --------- */
function addEditModule() {
  const current = collectEditedModules();
  current.push({ moduleName: "", duration: "", subModules: [{ subModuleName: "", briefDesc: "" }] });
  renderEditableModules(current);
}

function removeEditModule(index) {
  const current = collectEditedModules();
  current.splice(index, 1);
  renderEditableModules(current);
}

function addEditSubmodule(moduleIndex) {
  const current = collectEditedModules();
  current[moduleIndex].subModules = current[moduleIndex].subModules || [];
  current[moduleIndex].subModules.push({ subModuleName: "", briefDesc: "" });
  renderEditableModules(current);
}

function removeEditSubmodule(btn) {
  const sub = btn.closest(".submodule-edit-item");
  if (sub) sub.remove();
}

/* --------- Collect edited modules from modal --------- */
function collectEditedModules() {
  const modules = [];

  document.querySelectorAll("#editModulesContainer .module-edit-item").forEach(mod => {
    const moduleName = mod.querySelector(".module-name")?.value || "";
    const duration   = mod.querySelector(".module-duration")?.value || "";

    const subModules = [];
    mod.querySelectorAll(".submodule-edit-item").forEach(sub => {
      subModules.push({
        subModuleName: sub.querySelector(".submodule-title")?.value || "",
        briefDesc: sub.querySelector(".submodule-description")?.value || ""
      });
    });

    modules.push({ moduleName, duration, subModules });
  });

  return modules;
}

/* --------- Validate + Save (Separate Update API) --------- */
function saveEditedCourseModules() {
  if (!currentEditCourseId) {
    alert("❌ No course selected for edit.");
    return;
  }

  const modules = collectEditedModules();

  // Basic validations
  if (!modules.length) {
    alert("⚠ At least one module is required.");
    return;
  }
  for (let i = 0; i < modules.length; i++) {
    if (!modules[i].moduleName.trim() || !modules[i].duration.trim()) {
      alert(`⚠ Please fill Module ${i + 1} name and duration.`);
      return;
    }
    for (let j = 0; j < (modules[i].subModules || []).length; j++) {
      const s = modules[i].subModules[j];
      if (!s.subModuleName.trim() || !s.briefDesc.trim()) {
        alert(`⚠ Please fill Module ${i + 1} → Submodule ${j + 1}.`);
        return;
      }
    }
  }

  const token = $("#token").val();

  // ✅ Separate update API
  const payload = {
    courseId: currentEditCourseId,
    modules: modules,                 // send as array
    modulesJson: JSON.stringify(modules) // if backend prefers string, keep this too
  };

  $.ajax({
    url: contextPath + "/courses-modules-update",
    type: "POST",
    contentType: "application/json",
    headers: { "Authorization": "Bearer " + token },
    data: JSON.stringify(payload),
    success: function (res) {
      alert("✅ Course modules updated successfully!");
      const modal = bootstrap.Modal.getInstance(document.getElementById("editCourseModulesModal"));
      if (modal) modal.hide();
      location.reload();
    },
    error: function (xhr) {
      console.error(xhr);
      alert("❌ Update failed: " + (xhr.responseText || xhr.status));
    }
  });
}

/* --------- utils --------- */
function escapeHtml(str) {
  return String(str ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#039;");
}

function formatNowIST() {
  const d = new Date();
  return d.toLocaleString("en-IN", { timeZone: "Asia/Kolkata" });
}

function openModulesJsonModal() {
  $("#modulesJsonTextarea").val("");
  $("#modulesJsonError").addClass("d-none").text("");
  const modal = new bootstrap.Modal(document.getElementById("modulesJsonModal"));
  modal.show();
}

// Accepts: [{moduleName,duration,subModules:[{subModuleName,briefDesc}]}]
function applyModulesJson() {
  const raw = ($("#modulesJsonTextarea").val() || "").trim();
  const $err = $("#modulesJsonError");

  $err.addClass("d-none").text("");

  if (!raw) {
    $err.removeClass("d-none").text("Please paste JSON.");
    return;
  }

  let arr;
  try {
    arr = JSON.parse(raw);
  } catch (e) {
    $err.removeClass("d-none").text("Invalid JSON: " + e.message);
    return;
  }

  if (!Array.isArray(arr) || arr.length === 0) {
    $err.removeClass("d-none").text("JSON must be a non-empty array of modules.");
    return;
  }

  // Normalize + validate structure
  const modules = arr.map((m, i) => {
    const moduleName = (m.moduleName ?? m.module_name ?? "").toString().trim();
    const duration   = (m.duration ?? "").toString().trim();

    let subModules = m.subModules ?? m.sub_modules ?? [];
    if (!Array.isArray(subModules)) subModules = [];

    subModules = subModules.map((s) => ({
      subModuleName: (s.subModuleName ?? s.sub_module_name ?? "").toString().trim(),
      briefDesc:     (s.briefDesc ?? s.brief_desc ?? "").toString().trim()
    }));

    return { moduleName, duration, subModules };
  });

  // Required checks (same as your save validation)
  for (let i = 0; i < modules.length; i++) {
    if (!modules[i].moduleName || !modules[i].duration) {
      $err.removeClass("d-none").text(`Module ${i + 1}: moduleName and duration are required.`);
      return;
    }
    for (let j = 0; j < (modules[i].subModules || []).length; j++) {
      const s = modules[i].subModules[j];
      if (!s.subModuleName || !s.briefDesc) {
        $err.removeClass("d-none").text(`Module ${i + 1} → Submodule ${j + 1}: subModuleName and briefDesc are required.`);
        return;
      }
    }

    // Optional: if no submodule provided, auto-add one blank submodule so UI shows it
    if (!modules[i].subModules || modules[i].subModules.length === 0) {
      modules[i].subModules = [{ subModuleName: "", briefDesc: "" }];
    }
  }

  // ✅ Build the existing UI directly into #modulesContainer
  renderModulesIntoCreateForm(modules);

  // Close modal
  const modal = bootstrap.Modal.getInstance(document.getElementById("modulesJsonModal"));
  if (modal) modal.hide();
}

// Render modules array into the same structure your collectModules() expects
function renderModulesIntoCreateForm(modules) {
  const container = document.getElementById("modulesContainer");
  container.innerHTML = ""; // wipe existing
  moduleIndex = 0;

  modules.forEach((m) => {
    const idx = moduleIndex;

    const moduleDiv = document.createElement("div");
    moduleDiv.classList.add("module-item", "border", "p-3", "mt-3", "rounded");
    moduleDiv.setAttribute("data-index", idx);

    moduleDiv.innerHTML = `
      <h6>Module ${idx + 1}</h6>

      <label class="form-label">Module Name</label>
      <input type="text" class="form-control mb-2 module-name" placeholder="e.g., HTML Basics" value="${escapeHtml(m.moduleName)}">

      <label class="form-label">Duration</label>
      <input type="text" class="form-control mb-2 module-duration" placeholder="e.g., 2 weeks" value="${escapeHtml(m.duration)}">

      <div class="submodules-container"></div>
      <button type="button" class="btn btn-sm btn-outline-primary mt-2" onclick="addSubmodule(${idx})">+ Add Submodule</button>
    `;

    container.appendChild(moduleDiv);

    // Add submodules
    const subWrap = moduleDiv.querySelector(".submodules-container");
    (m.subModules || []).forEach((s) => {
      const subDiv = document.createElement("div");
      subDiv.classList.add("submodule-item", "border", "p-2", "mt-2", "rounded");

      subDiv.innerHTML = `
        <label class="form-label">Submodule Title</label>
        <input type="text" class="form-control mb-2 submodule-title" placeholder="e.g., Tags & Elements"
               value="${escapeHtml(s.subModuleName)}">

        <label class="form-label">Description</label>
        <textarea class="form-control submodule-description" placeholder="Brief description...">${escapeHtml(s.briefDesc)}</textarea>
      `;
      subWrap.appendChild(subDiv);
    });

    moduleIndex++;
  });
}


function downloadSampleMcqCsv() {
  const csvContent =
`question_text,option_a,option_b,option_c,option_d,correct_answer
What is Java?,Programming Language,Database,OS,Browser,A
Which keyword is used to inherit a class?,extends,implements,inherit,parent,A
Which HTML tag is used for links?,<a>,<p>,<div>,<span>,A`;

  const blob = new Blob([csvContent], { type: "text/csv;charset=utf-8;" });
  const url = URL.createObjectURL(blob);

  const a = document.createElement("a");
  a.href = url;
  a.download = "sample_mcq_upload.csv";
  a.click();

  URL.revokeObjectURL(url);
}



//Clone Course ------------------------------------------------------------------
let cloneSourceCourseId = null;

function cloneCourse(courseId, title) {
  cloneSourceCourseId = courseId;
  $("#cloneSourceCourseId").text(courseId);

  // ✅ Prefill title
  const safeTitle = (title || "").trim();
  $("#cloneTitle").val(safeTitle ? (safeTitle + " (New Edition)") : "");

  // reset editable fields
  $("#cloneInstructor").val("");
  $("#clonePrice").val("");
  $("#cloneDuration").val("");
  $("#cloneBatchSize").val("");
  $("#cloneImagePath").val("");
  $("#cloneStartDate").val("");

  const modal = new bootstrap.Modal(document.getElementById("cloneCourseModal"));
  modal.show();
}
function saveClonedCourse() {
  if (!cloneSourceCourseId) {
    alert("❌ Source course not selected.");
    return;
  }

  const title      = ($("#cloneTitle").val() || "").trim();
  const instructor = ($("#cloneInstructor").val() || "").trim();
  const price      = ($("#clonePrice").val() || "").trim();
  const duration   = ($("#cloneDuration").val() || "").trim();
  const batchSize  = ($("#cloneBatchSize").val() || "").trim();
  const imagePath  = ($("#cloneImagePath").val() || "").trim();
  const startDate  = ($("#cloneStartDate").val() || "").trim();

  if (!title)      { alert("⚠ Please enter Course Title."); return; }
  if (!instructor) { alert("⚠ Please enter Instructor."); return; }
  if (!price)      { alert("⚠ Please enter Price."); return; }
  if (!duration)   { alert("⚠ Please enter Duration."); return; }
  if (!batchSize)  { alert("⚠ Please enter Batch Size."); return; }
  if (!startDate)  { alert("⚠ Please select Start Date."); return; }

  const token = $("#token").val();

  const payload = {
    sourceCourseId: cloneSourceCourseId,
    title: title,
    instructor: instructor,
    price: price,
    duration: duration,
    batch_size: batchSize,
    image_path: imagePath,
    course_startdate: startDate
  };

  $.ajax({
    url: contextPath + "/courses/clone",  
    type: "POST",
    contentType: "application/json",
    headers: { "Authorization": "Bearer " + token },
    data: JSON.stringify(payload),
    success: function (res) {
      alert("✅ Course cloned successfully!");
      const modal = bootstrap.Modal.getInstance(document.getElementById("cloneCourseModal"));
      if (modal) modal.hide();
    //  location.reload();
    },
    error: function (xhr) {
      console.error(xhr);
      alert("❌ Clone failed: " + (xhr.responseText || xhr.status));
    }
  });
}

// Whenever any module checkbox changes
$(document).on(
  "change",
  "#modulesContainerModal input[type='checkbox']",
  function () {
      evaluateCourseCompletionEligibility();
  }
);




function evaluateCourseCompletionEligibility() {

    const totalModules =
        $("#modulesContainerModal input[type='checkbox']").length;

    const completedModules =
        $("#modulesContainerModal input[type='checkbox']:checked").length;

    // No modules → keep disabled
    if (totalModules === 0) {
        $("#courseCompletedCheckbox").prop("checked", false).prop("disabled", true);
        $("#courseCompleteHint").text("No modules available.");
        return;
    }

    // All modules completed → ENABLE checkbox
    if (completedModules === totalModules) {
        $("#courseCompletedCheckbox").prop("disabled", false);
        $("#courseCompleteHint")
            .text("All modules completed. You may mark the course as completed.")
            .removeClass("text-muted")
            .addClass("text-success");
    }
    // Partial completion → DISABLE checkbox
    else {
        $("#courseCompletedCheckbox")
            .prop("checked", false)
            .prop("disabled", true);

        $("#courseCompleteHint")
            .text("Complete all modules to enable course completion.")
            .removeClass("text-success")
            .addClass("text-muted");
    }
}

