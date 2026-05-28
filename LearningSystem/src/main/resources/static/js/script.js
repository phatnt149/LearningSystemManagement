function deleteProduct(url) {
    if (confirm("Bạn chắc chắn xóa?") === true) {
        fetch(url, {
            method: "delete"
        }).then(res => {
            if (res.status === 204)
                location.reload();
            else
                alert("Xóa thất bại!");
        });
    }
}

function showEditForm(id, name) {
        let newName = prompt("Edit section name:", name);
        if (newName) {
            let form = document.createElement("form");
            form.method = "post";
            form.action = "/admin/courses/section/update";

            form.innerHTML = `
                <input type="hidden" name="id" value="${id}">
                <input type="hidden" name="name" value="${newName}">
                <input type="hidden" name="courseId" value="${document.querySelector('[name=courseId]').value}">
            `;

            document.body.appendChild(form);
            form.submit();
        }
    }