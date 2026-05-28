/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */
function toggleDocForm(sectionId) {
    let el = document.getElementById("doc-form-" + sectionId);
    if (el) {
        el.style.display = (el.style.display === "none") ? "block" : "none";
    }
}

function showEditForm(id) {
    let btn = event.currentTarget;
    let name = btn.getAttribute("data-name");

    let newName = prompt("Edit section name:", name);

    if (newName) {
        let form = document.createElement("form");
        form.method = "post";
        form.action = "/LearningSystem/admin/courses/section/update";

        form.innerHTML = `
            <input type="hidden" name="id" value="${id}">
            <input type="hidden" name="name" value="${newName}">
            <input type="hidden" name="courseId" value="${document.querySelector('[name=courseId]').value}">
        `;

        document.body.appendChild(form);
        form.submit();
    }
}