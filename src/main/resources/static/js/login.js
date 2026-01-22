/* ======================================================================
   login.js  (Bootstrap 5 + Vanilla JavaScript)
   Replaced all jQuery ($, $.ajax) with Fetch + DOM API
   ====================================================================== */

/* ---------- Short Helper Functions ---------- */
const $id = (id) => document.getElementById(id);
const text = (id, value) => { if ($id(id)) $id(id).textContent = value ?? ''; };
const show = (id) => $id(id)?.classList.remove('d-none');
const hide = (id) => $id(id)?.classList.add('d-none');

/* ---------- Global Variables ---------- */
var contextPath = "/edura";
var emailOtpVerified = false;

/* ======================================================================
   1. VALIDATE USER  (GET valid-user/{username})
   ====================================================================== */
async function validateUser() {
    const username = ($id('email')?.value || "").trim();

    if (!username) {
        alert("Please enter a username.");
        return;
    }

    try {
        const res = await fetch(`valid-user/${encodeURIComponent(username)}`, { method: "GET" });
        if (!res.ok) throw new Error("Server error");

        const data = await res.json().catch(() => ({}));

        alert("OTP Sent Successfully!");
        console.log("validateUser response:", data);

    } catch (err) {
        text("error-message", "Try Again After Some Time");
        console.error("validateUser error:", err);
    }
}
window.validateUser = validateUser;


/* ======================================================================
   2. VALIDATE OTP (GET valid-user/{callFrom}/{username})
   ====================================================================== */
async function validateOTP(callFrom) {
    clearSignupError?.();
    clearLoginError?.();

    let username = "";

    if (String(callFrom) === "1") {
        username = ($id("emailReg")?.value || "").trim();
        if (!username) {
            showSignupError("Please enter a valid email.");
            return;
        }
    } else {
        username = ($id("emailLogin")?.value || "").trim();
        if (!username) {
            showLoginError("Please enter a valid email.");
            return;
        }
    }

    try {
        const url = `valid-user/${encodeURIComponent(callFrom)}/${encodeURIComponent(username)}`;
        const res = await fetch(url, { method: "GET" });
        if (!res.ok) throw new Error("Server error");

        const data = await res.json().catch(() => ({}));

        alert(JSON.stringify(data));
        alert("OTP sent to " + username);

        // Show OTP input depending on callFrom
        if (String(callFrom) === "1") {
            $id("otpInputGroupReg").style.display = "block";
        } else {
            $id("otpInputGroupLogin").style.display = "block";
        }

    } catch (err) {
        text("error-message", "Try Again After Some Time");
        console.error("validateOTP error:", err);
    }
}
window.validateOTP = validateOTP;


/* ======================================================================
   3. LOGIN BY OTP / PASSWORD  (POST /auth)
   ====================================================================== */
async function loginbyOTP(callFrom) {
    clearSignupError?.();
    clearLoginError?.();

    let username = "";
    let otpOrPwd = "";

    if (String(callFrom) === "1") {
        username = ($id("emailReg")?.value || "").trim();
        otpOrPwd = ($id("otpInputReg")?.value || "").trim();
    } else if (String(callFrom) === "2") {
        username = ($id("emailLogin")?.value || "").trim();
        otpOrPwd = ($id("otpInputLogin")?.value || "").trim();
    } else {
        username = ($id("signinEmail")?.value || "").trim();
        otpOrPwd = ($id("signinPassword")?.value || "").trim();
    }

    const password = typeof sha256 === "function" ? sha256(otpOrPwd) : otpOrPwd;

    const payload = {
        email: username,
        password: password,
		callFrom: callFrom
    };

    try {
        const res = await fetch(`${contextPath}/auth`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            showSignupError("Invalid Username and Password");
            showLoginError("Invalid Username and Password");
            text("error-message", "Invalid Username and Password");
            throw new Error("Invalid Login");
        }

        const data = await res.json();

        $id("tokenInput")?.setAttribute("value", data.token);
        $id("roleId")?.setAttribute("value", data.roleId);
        $id("myForm")?.submit();

    } catch (err) {
        showSignupError("Invalid Username and Password");
        showLoginError("Invalid Username and Password");
        text("error-message", "Invalid Username and Password");
        console.error("loginbyOTP error:", err);
    }
}
window.loginbyOTP = loginbyOTP;


/* ======================================================================
   4. NAVBAR COLLAPSE ON MOBILE
   ====================================================================== */
document.addEventListener("DOMContentLoaded", () => {
    const navbar = $id("mainNavbar");
    const navLinks = document.querySelectorAll(".nav-link:not(.dropdown-toggle), .dropdown-item");

    navLinks.forEach(link => {
        link.addEventListener("click", () => {
            if (window.innerWidth < 992) {
                const bsCollapse = new bootstrap.Collapse(navbar, { toggle: false });
                bsCollapse.hide();
            }
        });
    });
});


/* ======================================================================
   5. PAYMENT MODAL + EMAIL OTP CHECK
   ====================================================================== */

function openPaymentModal(courseId, amount) {
	
	$id("payEmail").readOnly = false;
	$id("payEmail")?.classList.remove("bg-light");

	const sendBtn = $id("btnSendEmailOtp");
	if (sendBtn) sendBtn.disabled = false;

	
    emailOtpVerified = false;
    $id("paymentButton").disabled = true;
    hide("verifyGuardMsg");

    // Clear fields
    ["payEmail", "emailOtp", "payMobile", "txnRef", "voucherCode"].forEach(id => {
        if ($id(id)) $id(id).value = "";
    });

    text("emailOtpSendMsg", "");
    text("emailOtpVerifyMsg", "");
    hide("emailOtpRow");

    show("txnField");
    hide("voucherField");

    $id("paymentMethod").value = "";

    $id("hiddenCourseId").value = courseId;
    $id("hiddenAmount").value = amount;
    text("paymentCourseId", courseId);
    text("paymentAmount", "₹" + amount);

    new bootstrap.Modal($id("paymentModal")).show();
}
window.openPaymentModal = openPaymentModal;


async function sendEmailOtp() {
    const email = ($id("payEmail")?.value || "").trim();
    if (!email) { alert("Please enter email"); return; }
	
	
	try {
	       const url = `valid-user/${encodeURIComponent('0')}/${encodeURIComponent(email)}`;
	       const res = await fetch(url, { method: "GET" });
	       if (!res.ok) throw new Error("Server error");

	       const data = await res.json().catch(() => ({}));

	        text("emailOtpSendMsg", "OTP sent to your email.");
			show("emailOtpRow");
	        alert("OTP sent to " + email);

	   } catch (err) {
	       text("error-message", "Try Again After Some Time");
	       console.error("validateOTP error:", err);
	   }
	   
}
window.sendEmailOtp = sendEmailOtp;


async function verifyEmailOtp() {
  const emailEl = $id("payEmail");
  const otpEl = $id("emailOtp");

  const email = (emailEl?.value || "").trim();
  const otp = (otpEl?.value || "").trim();

  if (!email || !otp) {
    alert("Enter email and OTP");
    return;
  }

  try {
    const url = `valid-user/verifyotp/${encodeURIComponent(otp)}/${encodeURIComponent(email)}`;
    const res = await fetch(url, { method: "GET" });
    if (!res.ok) throw new Error("Server error");

    const data = await res.json().catch(() => ({}));
    alert(JSON.stringify(data));

    if (data.isVerified === "Y") {
      emailOtpVerified = true;

      // ✅ Success message
	  text("emailOtpSendMsg", "Email verified successfully.");
	  $id("emailOtpSendMsg")?.classList.remove("text-success", "text-danger");
	  $id("emailOtpSendMsg")?.classList.add("text-success");

      // ✅ Hide OTP Row after successful verification
      hide("emailOtpRow");

      // ✅ Make Email Readonly (locked)
      if (emailEl) {
        emailEl.readOnly = true;
        emailEl.classList.add("bg-light"); // optional visual cue
      }

      // ✅ Optional: Disable Send OTP button after verified
      const sendBtn = $id("btnSendEmailOtp");
      if (sendBtn) {
        sendBtn.disabled = true;
        sendBtn.classList.add("disabled");
      }

      // ✅ Enable Proceed button
      hide("verifyGuardMsg");
      $id("paymentButton").disabled = false;
    } else {
      emailOtpVerified = false;
      text("emailOtpVerifyMsg", "Invalid OTP. Please try again.");
      $id("emailOtpVerifyMsg")?.classList.remove("text-success");
      $id("emailOtpVerifyMsg")?.classList.add("text-danger");
    }
  } catch (err) {
    text("error-message", "Try Again After Some Time");
    console.error("verifyEmailOtp error:", err);
  }
}
window.verifyEmailOtp = verifyEmailOtp;



function togglePaymentFields() {
    const method = $id("paymentMethod").value;
    if (method === "Voucher") {
        hide("txnField");
        show("voucherField");
    } else {
        show("txnField");
        hide("voucherField");
    }
}
window.togglePaymentFields = togglePaymentFields;

async function submitPayment() {
  if (!emailOtpVerified) {
    show("verifyGuardMsg");
    return;
  }

  const paymentMethod = $id("paymentMethod")?.value;

  // ✅ Only Voucher allowed
  if (paymentMethod !== "Voucher") {
    alert("Only Pay Through Voucher code, Working On other Payment Method");
    return;
  }

  const courseId = ($id("hiddenCourseId")?.value || "").trim();
  const voucherCode = ($id("voucherCode")?.value || "").trim();
  const issuedTo = ($id("payEmail")?.value || "").trim(); // email

  if (!courseId) { alert("CourseId missing"); return; }
  if (!issuedTo) { alert("Email missing"); return; }
  if (!voucherCode) { alert("Enter voucher code"); return; }

  const payload = {
    voucherCode: voucherCode,
    courseId: courseId,
    issuedTo: issuedTo
  };

  try {
    const res = await fetch(`${contextPath}/voucher/consume`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    // Backend is returning 200 / EXPECTATION_FAILED etc.
    const data = await res.json().catch(() => ({}));

    if (data && data.status === "SUCCESS") {
      // ✅ close modal
      const modal = bootstrap.Modal.getInstance($id("paymentModal"));
      modal?.hide();

      // ✅ show success message
      alert("Voucher redeemed successfully. You can Login with Your Email Id for further Update.");
      return;
    }

    // ❌ Failed case: show backend message if available
    alert(data?.message || "Somthing went wrong!");
  } catch (err) {
    console.error("voucher/consume error:", err);
    alert("Somthing went wrong!");
  }
}
window.submitPayment = submitPayment;




/* ======================================================================
   6. ERROR HANDLER HELPERS
   ====================================================================== */
function showSignupError(message) {
    const box = $id("signupErrorMsg");
    if (!box) return;
    box.innerText = message;
    box.style.display = "inline";
}

function clearSignupError() {
    const box = $id("signupErrorMsg");
    if (!box) return;
    box.style.display = "none";
}

function showLoginError(message) {
    const box = $id("loginErrorMsg");
    if (!box) return;
    box.innerText = message;
    box.style.display = "inline";
}

function clearLoginError() {
    const box = $id("loginErrorMsg");
    if (!box) return;
    box.style.display = "none";
}



  // ======= CONFIG (change these) =======
  const ENQ_WHATSAPP_NUMBER = "9643091305"; // <-- with country code, no + (example)
  const ENQ_CALL_NUMBER     = "+918976565340"; // <-- your call number

  // Toggle open/close
  function toggleEnq(){
    const body = document.getElementById("enqBody");
    const arrow = document.getElementById("enqArrow");
    body.classList.toggle("show");
    arrow.style.transform = body.classList.contains("show") ? "rotate(180deg)" : "rotate(0deg)";
  }

  // Build WhatsApp message + set links
  function buildEnqLinks(){
    const name   = (document.getElementById("enqName").value || "").trim();
    const mobile = (document.getElementById("enqMobile").value || "").trim();
    const course = (document.getElementById("enqCourse").value || "").trim();

    const msg =
      `Hello Edura Team,%0A` +
      `I want to enquire about:%0A` +
      `  ${encodeURIComponent(course || "N/A")}%0A` +
      `Name: ${encodeURIComponent(name || "N/A")}%0A` +
      `Mobile: ${encodeURIComponent(mobile || "N/A")}%0A` +
      `Please connect with me.`;

    const waLink = `https://wa.me/${ENQ_WHATSAPP_NUMBER}?text=${msg}`;
   // document.getElementById("enqWhatsAppBtn").href = waLink;

    
  }

  // Submit Enquiry (you can change this to your API)
  function submitQuickEnquiry(){
    const name   = (document.getElementById("enqName").value || "").trim();
    const mobile = (document.getElementById("enqMobile").value || "").trim();
    const course = (document.getElementById("enqCourse").value || "").trim();
     const email  = (document.getElementById("enqEmail").value || "").trim();

    if(!name){ alert("Please enter your name."); return; }
    if(!/^[0-9]{10}$/.test(mobile)){ alert("Please enter a valid 10-digit mobile number."); return; }
    if(!course){ alert("Please enter course name."); return; }
    if(!email){ alert("Please enter your Email."); return; }
	
	
	//////////////////////////////////////////
	
	
	const data = {
		        name: name,
		        email: email,
		        phone: mobile,
		        message: course,
		        enqType: "GENERAL"
		      };
	  
	//  alert(data);

		      $.ajax({
		        type: "POST",
		        url: contextPath + "/internship/apply",
		        contentType: "application/json",
		        data: JSON.stringify(data),

		        success: function (resp) {
					document.getElementById("enqMobile").value=""; 
					document.getElementById("enqMobile").value= "";
					document.getElementById("enqCourse").value = "";
					document.getElementById("enqEmail").value = "";
		        },

		        error: function () {
					document.getElementById("enqMobile").value=""; 
					document.getElementById("enqMobile").value= "";
					document.getElementById("enqCourse").value = "";
					document.getElementById("enqEmail").value = "";
		        },
		        complete: function () {
					// Update WhatsApp + Call links with latest details
		          buildEnqLinks();
		        }
		      });
	
	
	
	////////////////////////////////////////////////////
	

    
   

    // OPTION A: Directly open WhatsApp after form submit:
   // window.open(document.getElementById("enqWhatsAppBtn").href, "_blank");

  
	
	
	
	
	
  }

  // Keep WhatsApp/Call links updated as user types
  ["enqName","enqMobile","enqCourse"].forEach(id=>{
    const el = document.getElementById(id);
    if(el) el.addEventListener("input", buildEnqLinks);
  });

  // Initialize links once
  document.addEventListener("DOMContentLoaded", buildEnqLinks);


