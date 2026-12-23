//Backend API base URL
const API_BASE_URL = "/api";

//Load doctors when dashboard opens
document.addEventListener("DOMContentLoaded",function(){
loadDoctors();
loadAppointmentsSummary();

setInterval(loadAppointmentsSummary,30000);
});

//1.Load all doctors
async function loadDoctors(){
try{
const response = await
fetch(`${API_BASE_URL}/doctors`);
if(!response.ok){
throw new Error("Unable to load doctors");
}
const doctors = await response.json();

const doctorList = document.getElementById("doctorList");
const doctorSelect = document.getElementById("doctorId");

 doctorList.innerHTML ="";
 doctorSelect.innerHTML = '<option value ="">Choose a doctor</option>';

 document.getElementById("totalDoctors").textContent = doctors.length;

 doctors.forEach(doctor =>{

 //Show doctor card
 const card = document.createElement("div");
 card.className = "doctor-card";

 card.innerHTML = `
     <h3>${doctor.name}</h3>
     <p><strong>Specialty:</strong> ${doctor.specialty}</p>
     <p><strong>Available Time:</strong> ${doctor.availableTime}</p>
 `;

 doctorList.appendChild(card);

 //Add doctor to booking dropdown
 const option = document.createElement("option");
 option.value = doctor.id;
 option.textContent = doctor.name;

 doctorSelect.appendChild(option);
 });

}catch(error){
console.error("Doctor loading error:",error);
document.getElementById("doctorList").textContent ="Unable to load doctors. Please check the backend.";
 }
}

//2.Check available appointment slots
document.getElementById("checkSlotsBtn").addEventListener("click" ,async function(){
const doctorId = document.getElementById("doctorId").value;
const date = document.getElementById("appointmentDate").value;
const timeSelect = document.getElementById("appointmentTime");


timeSelect.innerHTML = '<option value=""> Choose a time slot</option>';
  if(!doctorId || !date){
  alert("Please select a doctor and appointment date.");
  return;
  }
  try{
  const response = await fetch(
  `${API_BASE_URL}/doctors/${doctorId}/slots?date=${date}`);
  const slots = await response.json();

  if(!response.ok){
  throw new Error(slots.message || "Unable to load slots");
  }

  if(slots.length === 0){
  alert("No available slots for this date.");
  return;
  }

  slots.forEach(slot => {
  const option = document.createElement("option");
  option.value = slot;
  option.textContent =slot;
  timeSelect.appendChild(option);
  });
    }catch(error){
    console.error("slot loading error.",error);
    alert(error.message);
    }
});

//Time conversion function
function convertTo24Hour(time) {
    const match = time.trim().toUpperCase().match(/^(\d{1,2}):(\d{2})(AM|PM)$/);

    if (!match) {
        throw new Error("Invalid appointment time format");
    }

    let hours = Number(match[1]);
    const minutes = match[2];
    const period = match[3];

    if (period === "PM" && hours !== 12) {
        hours += 12;
    }

    if (period === "AM" && hours === 12) {
        hours = 0;
    }

    return `${String(hours).padStart(2, "0")}:${minutes}:00`;
}


//3.Book an appointment
document.getElementById("bookingForm").addEventListener("submit",async function(event){
   event.preventDefault();

   const bookingDate = {
   doctorId: Number(document.getElementById("doctorId").value),
   patientName: document.getElementById("patientName").value.trim(),
   phoneNumber: document.getElementById("phoneNumber").value.trim(),
   appointmentDate: document.getElementById("appointmentDate").value,
   appointmentTime: convertTo24Hour(document.getElementById("appointmentTime").value),
   phoneNumberConfirmed: document.getElementById("phoneNumberConfirmed").checked
   };
  const message = document.getElementById("bookingMessage");

  try{
  const response =await fetch(`${API_BASE_URL}/appointments`,{
     method: "POST",
     headers:{
     "Content-Type":"application/json"},
     body: JSON.stringify(bookingDate)
     });
     const result = await response.json();

     if(!response.ok){
     throw new Error(result.message || "Booking failed");
     }

     message.textContent = "Appointment booked successfully! Appointment ID:" +result.id;

     message.style.color = "green";

     document.getElementById("bookingForm").reset();

     loadAppointmentsSummary();
     }catch(error){
     message.textContent = error.message;
     message.style.color = "red";
     }
});

//4.Search appointment history by phone number
document.getElementById("historyForm").addEventListener("submit", async function (event){

event.preventDefault();
const phoneNumber = document.getElementById("historyPhone").value.trim();

const appointmentList = document.getElementById("appointmentList");

try{
const response = await fetch(
    `${API_BASE_URL}/appointments?phoneNumber=${encodeURIComponent(phoneNumber)}`
);
const appointments = await response.json();

if(!response.ok){
throw new Error("Unable to find appointments");
}

appointmentList.innerHTML ="";

if(appointments.length === 0){
appointmentList.textContent = "NO appointments found.";
return;
}

appointments.forEach(appointment => {

const card = document.createElement("div");
card.className = "appointment-card";

card.innerHTML = `<p><strong>Appointment ID:</strong>${appointment.id}</p>
                  <p><strong>Doctor:</strong>${appointment.doctor.name}</p>
                  <p><strong> Patient:</strong>${appointment.patientName}</p>
                  <p><strong> Date:</strong>${appointment.appointmentDate}</p>
                  <p><strong> Time:</strong>${appointment.appointmentTime}</p>
                  <p><strong> Status:</strong> <span class="status-badge ${appointment.status.toLowerCase()}">
                  ${appointment.status}</span></p>
                  `;

                  if(appointment.status ==="BOOKED"){
                  const cancelButton = document.createElement("button");
                  cancelButton.textContent = "Cancel Appointment";
                  cancelButton.addEventListener("click",function(){
                  cancelAppointment(appointment.id,phoneNumber);
                  });

                  card.appendChild(cancelButton);
                  }
                  appointmentList.appendChild(card);
                  });

                  }catch(error){
                  console.error("History error:", error);
                  appointmentList.textContent = error.message;
                  }
});


//5.Cancel appointment
async function cancelAppointment(appointmentId,phoneNumber){
const confirmed = confirm("Are you sure you want to cancel this appointment?");

if(!confirmed){
return;
}

try{
const response = await fetch(`${API_BASE_URL}/appointments/${appointmentId}/cancel`,
{
 method: "POST",
 headers:{
 "Content-Type":"application/json"},
 body:JSON.stringify({
 phoneNumber:phoneNumber,
 cancellationConfirmed: true
 })
}
);
const result = await response.json();

if(!response.ok){
throw new Error(result.message || "Cancellation failed");
}

alert("appointment cancelled successfully.");

document.getElementById("historyForm").requestSubmit();

loadAppointmentsSummary();

}catch(error){
alert(error.message);
}
}

//6.Load appointment summary
async function loadAppointmentsSummary() {
    try {
        const response = await fetch(
            `${API_BASE_URL}/appointments/summary`
        );

        if (!response.ok) {
            throw new Error("Unable to load summary");
        }

        const summary = await response.json();

        document.getElementById("totalAppointments").textContent =
            summary.totalAppointments;

        document.getElementById("bookedAppointments").textContent =
            summary.bookedAppointments;

        console.log("Dashboard statistics updated successfully");

    } catch (error) {
        console.error("Summary error:", error);
    }
}

// 7. Hamburger Menu
const menuToggle = document.getElementById("menuToggle");
const sidebar = document.getElementById("sidebar");

menuToggle.addEventListener("click", function(){

    sidebar.classList.toggle("show");

    const isOpen = sidebar.classList.contains("show");

    menuToggle.setAttribute("aria-expanded", isOpen);

    menuToggle.textContent = isOpen ? "✕" : "☰";

});

// Close menu after selecting a navigation option
document.querySelectorAll(".nav-link").forEach(link => {

    link.addEventListener("click", function(){

        sidebar.classList.remove("show");

        menuToggle.textContent = "☰";

        menuToggle.setAttribute("aria-expanded", "false");

        document.querySelectorAll(".nav-link").forEach(item => {
            item.classList.remove("active");
        });

        this.classList.add("active");

    });

});


// 8. AI Voice Assistant Controls

document.addEventListener("DOMContentLoaded", function () {

    const startVoiceBtn = document.getElementById("startVoiceBtn");
    const stopVoiceBtn = document.getElementById("stopVoiceBtn");
    const voiceStatusText = document.getElementById("voiceStatusText");
    const voiceStatusIndicator = document.getElementById("voiceStatusIndicator");
    const voiceMessage = document.getElementById("voiceMessage");

    // Update voice assistant status
    async function checkVoiceStatus() {
        try {
            const response = await fetch(`${API_BASE_URL}/voice/status`);

            if (!response.ok) {
                throw new Error("Unable to check voice status");
            }

            const result = await response.json();

            if (result.running) {
                voiceStatusText.textContent = "Voice Assistant Running";
                voiceStatusIndicator.className = "status-dot running";

                startVoiceBtn.disabled = true;
                stopVoiceBtn.disabled = false;

            } else {
                voiceStatusText.textContent = "Voice Assistant Stopped";
                voiceStatusIndicator.className = "status-dot stopped";

                startVoiceBtn.disabled = false;
                stopVoiceBtn.disabled = true;
            }

        } catch (error) {
            voiceStatusText.textContent = "Status unavailable";
            console.error("Voice status error:", error);
        }
    }

    // Start voice assistant
    startVoiceBtn.addEventListener("click", async function () {

        startVoiceBtn.disabled = true;
        voiceMessage.textContent = "Starting voice assistant...";

        try {
            const response = await fetch(`${API_BASE_URL}/voice/start`, {
                method: "POST"
            });

            const result = await response.json();

            if (!response.ok) {
                throw new Error(result.message || "Unable to start assistant");
            }

            voiceMessage.textContent = result.message;
            voiceMessage.style.color = "green";

        } catch (error) {
            voiceMessage.textContent = error.message;
            voiceMessage.style.color = "red";
        }

        await checkVoiceStatus();
    });

    // Stop voice assistant
    stopVoiceBtn.addEventListener("click", async function () {

        stopVoiceBtn.disabled = true;
        voiceMessage.textContent = "Stopping voice assistant...";

        try {
            const response = await fetch(`${API_BASE_URL}/voice/stop`, {
                method: "POST"
            });

            const result = await response.json();

            if (!response.ok) {
                throw new Error(result.message || "Unable to stop assistant");
            }

            voiceMessage.textContent = result.message;
            voiceMessage.style.color = "green";

        } catch (error) {
            voiceMessage.textContent = error.message;
            voiceMessage.style.color = "red";
        }

        await checkVoiceStatus();
    });

    // Check status when dashboard opens
    checkVoiceStatus();

    // Refresh status every 5 seconds
    setInterval(checkVoiceStatus, 5000);

});