"""Generate the draw.io (diagrams.net) design files for the project.

Run from the repository root:
    python tools/generate_diagrams.py

Outputs are written to docs/design/*.drawio and can be opened directly in
app.diagrams.net (or the draw.io desktop app) for further editing.
"""

import html
import pathlib


OUT_DIR = pathlib.Path("docs/design")


def esc(value):
    return html.escape(str(value), quote=False).replace("\n", "&#10;")


def vertex(cell_id, label, x, y, w, h, style):
    return (
        f'<mxCell id="{cell_id}" value="{esc(label)}" style="{style}" '
        f'vertex="1" parent="1">'
        f'<mxGeometry x="{x}" y="{y}" width="{w}" height="{h}" as="geometry" />'
        f'</mxCell>'
    )


def edge(cell_id, src, dst, label="", style=""):
    base = "edgeStyle=orthogonalEdgeStyle;rounded=0;html=1;endArrow=block;endFill=1;"
    style = base + style
    label_attr = f' value="{esc(label)}"' if label else ""
    return (
        f'<mxCell id="{cell_id}"{label_attr} style="{style}" edge="1" '
        f'parent="1" source="{src}" target="{dst}">'
        f'<mxGeometry relative="1" as="geometry" />'
        f'</mxCell>'
    )


def document(name, cells, page_w=1169, page_h=827):
    safe = name.lower().replace(" ", "_").replace("-", "_")
    return "\n".join(
        [
            '<?xml version="1.0" encoding="UTF-8"?>',
            '<mxfile host="app.diagrams.net" agent="Codex" version="24.0.0">',
            f'<diagram id="{safe}" name="{name}">',
            (
                f'<mxGraphModel dx="1200" dy="800" grid="1" gridSize="10" '
                f'guides="1" tooltips="1" connect="1" arrows="1" fold="1" '
                f'page="1" pageScale="1" pageWidth="{page_w}" pageHeight="{page_h}" '
                f'math="0" shadow="0">'
            ),
            "<root>",
            '<mxCell id="0" />',
            '<mxCell id="1" parent="0" />',
            *cells,
            "</root>",
            "</mxGraphModel>",
            "</diagram>",
            "</mxfile>",
        ]
    )


BOX = "rounded=1;whiteSpace=wrap;html=1;fillColor={};strokeColor={};"
BLUE = BOX.format("#dae8fc", "#6c8ebf")
GREEN = BOX.format("#d5e8d4", "#82b366")
ORANGE = BOX.format("#ffe6cc", "#d79b00")
RED = BOX.format("#f8cecc", "#b85450")
YELLOW = BOX.format("#fff2cc", "#d6b656")
ENTITY = (
    "rounded=0;whiteSpace=wrap;html=1;fillColor=#dae8fc;strokeColor=#6c8ebf;"
    "verticalAlign=top;align=left;spacing=6;"
)
ACTOR = (
    "shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;"
    "outlineConnect=0;fillColor=#fff2cc;strokeColor=#d6b656;"
)
USECASE = "ellipse;whiteSpace=wrap;html=1;fillColor=#e1d5e7;strokeColor=#9673a6;"
STATE = BOX.format("#d5e8d4", "#82b366")
NOTE = "shape=note;whiteSpace=wrap;html=1;fillColor=#fff2cc;strokeColor=#d6b656;size=16;"
CARD = "rounded=0;whiteSpace=wrap;html=1;fillColor=#ffffff;strokeColor=#909090;"


def architecture():
    cells = [
        vertex("client", "Vue 3 SPA\nElement Plus · Pinia · Axios · ECharts", 60, 60, 320, 100, BLUE),
        vertex("security", "Spring Security\nSession auth · Role checks", 60, 240, 260, 90, YELLOW),
        vertex("controller", "Controllers\nREST API endpoints", 420, 200, 220, 90, GREEN),
        vertex("service", "Services\nBusiness logic & permissions", 700, 200, 220, 90, GREEN),
        vertex("repo", "Repositories\nSpring Data JPA", 980, 200, 220, 90, GREEN),
        vertex("mysql", "MySQL 8\nkanban_system", 420, 500, 240, 110, ORANGE),
        vertex("files", "Local file storage\nuploads/", 820, 500, 240, 110, RED),
    ]
    cells += [
        edge("e1", "client", "controller", "HTTP / JSON"),
        edge("e2", "controller", "service", "DTOs"),
        edge("e3", "service", "repo", "entities"),
        edge("e4", "repo", "mysql", "JPA / JDBC"),
        edge("e5", "service", "files", "file I/O"),
        edge("e6", "security", "service", "authorizes", "dashed=1;endArrow=none;"),
    ]
    return document("01 System Architecture", cells)


def use_case():
    actors = [
        ("visitor", "Visitor", 50, 70),
        ("leader", "Team Leader", 50, 220),
        ("member", "Member", 50, 390),
        ("advisor", "Faculty Advisor", 50, 570),
    ]
    cases = [
        ("uc_register", "Register", 300, 50),
        ("uc_login", "Login", 300, 130),
        ("uc_project", "Manage Project", 300, 230),
        ("uc_members", "Manage Members & Roles", 300, 320),
        ("uc_task", "Create / Assign / Delete Task", 300, 410),
        ("uc_status", "Update Task Status", 300, 500),
        ("uc_upload", "Upload Document", 620, 70),
        ("uc_download", "Download Document", 620, 170),
        ("uc_charts", "View Progress Charts", 620, 270),
        ("uc_view", "View Advised Projects", 620, 370),
        ("uc_feedback", "Leave Feedback", 620, 470),
    ]
    cells = [vertex(aid, alabel, ax, ay, 80, 70, ACTOR) for aid, alabel, ax, ay in actors]
    cells += [vertex(cid, clabel, cx, cy, 210, 56, USECASE) for cid, clabel, cx, cy in cases]
    links = [
        ("visitor", "uc_register"), ("visitor", "uc_login"),
        ("leader", "uc_login"), ("leader", "uc_project"), ("leader", "uc_members"),
        ("leader", "uc_task"), ("leader", "uc_status"), ("leader", "uc_upload"),
        ("leader", "uc_download"), ("leader", "uc_charts"),
        ("member", "uc_login"), ("member", "uc_status"), ("member", "uc_upload"),
        ("member", "uc_download"), ("member", "uc_charts"),
        ("advisor", "uc_login"), ("advisor", "uc_view"), ("advisor", "uc_download"),
        ("advisor", "uc_feedback"), ("advisor", "uc_charts"),
    ]
    for i, (src, dst) in enumerate(links):
        cells.append(edge(f"l{i}", src, dst, "", "endArrow=none;"))
    return document("02 Use Case Diagram", cells)


def er_diagram():
    entities = [
        ("users", "users\n----------\nid (PK)\nusername\npassword_hash\nreal_name\nemail\ncreated_at", 40, 90, 220, 230),
        ("projects", "projects\n----------\nid (PK)\nname\ndescription\nleader_id (FK)\nstatus\ncreated_at", 500, 70, 250, 240),
        ("members", "project_members\n----------\nid (PK)\nproject_id (FK)\nuser_id (FK)\nproject_role\njoined_at\nUNIQUE(project, user)", 250, 500, 250, 210),
        ("tasks", "tasks\n----------\nid (PK)\nproject_id (FK)\ntitle\ndescription\nassignee_id (FK)\ncreator_id (FK)\nstart_date\ndue_date\nstatus\ncompleted_at\ncreated_at\nupdated_at", 560, 460, 250, 300),
        ("documents", "project_documents\n----------\nid (PK)\nproject_id (FK)\nuploader_id (FK)\nfile_name\nfile_path\nfile_size\ncategory\nuploaded_at", 40, 520, 230, 240),
        ("feedback", "advisor_feedback\n----------\nid (PK)\nproject_id (FK)\nadvisor_id (FK)\ncontent\ncreated_at", 890, 520, 240, 180),
    ]
    cells = [vertex(eid, label, x, y, w, h, ENTITY) for eid, label, x, y, w, h in entities]
    cells.append(
        vertex(
            "note",
            "Advisor = project_members row\nwith project_role = ADVISOR\n(one or more, added by the leader)",
            250,
            340,
            300,
            110,
            NOTE,
        )
    )
    rels = [
        ("r1", "users", "projects", "leads 1..*"),
        ("r3", "projects", "members", "1..*"),
        ("r4", "users", "members", "1..*"),
        ("r5", "projects", "tasks", "1..*"),
        ("r6", "users", "tasks", "assigned 0..*"),
        ("r7", "projects", "documents", "1..*"),
        ("r8", "users", "documents", "uploads 0..*"),
        ("r9", "projects", "feedback", "1..*"),
        ("r10", "users", "feedback", "writes 0..*"),
    ]
    for rid, src, dst, label in rels:
        cells.append(edge(rid, src, dst, label))
    return document("03 ER Diagram", cells)


def state_machine():
    cells = [
        vertex("todo", "To Do", 60, 180, 180, 90, STATE),
        vertex("doing", "In Progress", 340, 180, 180, 90, STATE),
        vertex("done", "Completed", 620, 180, 180, 90, STATE),
        vertex("overdue", "Overdue (derived)\nstatus != COMPLETED\nAND due_date < now()", 300, 420, 320, 110, NOTE),
    ]
    cells += [
        edge("s1", "todo", "doing", "start"),
        edge("s2", "doing", "done", "complete"),
        edge("s3", "done", "doing", "reopen (optional)", "dashed=1;"),
        edge("s4", "overdue", "todo", "flags", "dashed=1;endArrow=none;"),
        edge("s5", "overdue", "doing", "flags", "dashed=1;endArrow=none;"),
    ]
    return document("04 Task State Machine", cells, page_w=900, page_h=620)


def methodology():
    steps = [
        ("Requirements", 60), ("Design", 240), ("Implementation", 420),
        ("Testing", 600), ("Change Request", 780), ("Defense", 960),
    ]
    cells = [vertex(f"m{i}", label, x, 120, 150, 90, BLUE) for i, (label, x) in enumerate(steps)]
    cells += [
        edge("a1", "m0", "m1", ""),
        edge("a2", "m1", "m2", ""),
        edge("a3", "m2", "m3", ""),
        edge("a4", "m3", "m4", ""),
        edge("a5", "m4", "m5", ""),
        edge("a6", "m3", "m2", "fix & retest", "dashed=1;"),
    ]
    checkpoints = [
        ("Day 2 design review", 240, 300),
        ("Day 5 working MVP", 420, 300),
        ("Day 6 change request", 780, 300),
        ("Day 8 peer testing", 600, 300),
        ("Day 10 live defense", 960, 300),
    ]
    for i, (label, x, y) in enumerate(checkpoints):
        cells.append(vertex(f"c{i}", label, x, y, 170, 60, YELLOW))
    return document("05 Development Methodology", cells)


def wireframes():
    cells = []
    # Login frame
    cells += [
        vertex("lf", "Login", 40, 60, 320, 360, "rounded=0;whiteSpace=wrap;html=1;fillColor=#f5f5f5;strokeColor=#333333;verticalAlign=top;"),
        vertex("lu", "Username", 80, 130, 240, 48, CARD),
        vertex("lp", "Password", 80, 210, 240, 48, CARD),
        vertex("lb", "Login", 80, 300, 240, 56, "rounded=1;whiteSpace=wrap;html=1;fillColor=#409eff;strokeColor=#409eff;fontColor=#ffffff;"),
    ]
    # Dashboard frame
    cells += [
        vertex("df", "Dashboard", 420, 60, 460, 380, "rounded=0;whiteSpace=wrap;html=1;fillColor=#f5f5f5;strokeColor=#333333;verticalAlign=top;"),
        vertex("ds", "Sidebar", 440, 120, 120, 300, "rounded=0;whiteSpace=wrap;html=1;fillColor=#1e2a3a;strokeColor=#1e2a3a;fontColor=#ffffff;"),
        vertex("dc1", "Active projects", 590, 120, 120, 70, CARD),
        vertex("dc2", "Open tasks", 730, 120, 120, 70, CARD),
        vertex("dc3", "Completed", 590, 220, 120, 70, CARD),
        vertex("dc4", "Overdue", 730, 220, 120, 70, CARD),
        vertex("dr", "Recent projects", 590, 320, 260, 100, CARD),
    ]
    # Kanban frame
    cells += [
        vertex("kf", "Kanban Board", 940, 60, 500, 520, "rounded=0;whiteSpace=wrap;html=1;fillColor=#f5f5f5;strokeColor=#333333;verticalAlign=top;"),
        vertex("k1", "To Do", 970, 120, 110, 40, GREEN),
        vertex("k2", "In Progress", 1090, 120, 110, 40, YELLOW),
        vertex("k3", "Completed", 1210, 120, 110, 40, BLUE),
        vertex("k4", "Overdue", 1330, 120, 90, 40, RED),
        vertex("t1", "Task A", 970, 180, 110, 60, CARD),
        vertex("t2", "Task B", 970, 260, 110, 60, CARD),
        vertex("t3", "Task C", 1090, 180, 110, 60, CARD),
        vertex("t4", "Task D", 1210, 180, 110, 60, CARD),
        vertex("t5", "Task E", 1330, 180, 90, 60, CARD),
    ]
    return document("06 UI Wireframes", cells, page_w=1500, page_h=650)


def main():
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    diagrams = {
        "01_system_architecture.drawio": architecture(),
        "02_use_case.drawio": use_case(),
        "03_er_diagram.drawio": er_diagram(),
        "04_task_state_machine.drawio": state_machine(),
        "05_development_methodology.drawio": methodology(),
        "06_ui_wireframes.drawio": wireframes(),
    }
    for filename, content in diagrams.items():
        (OUT_DIR / filename).write_text(content, encoding="utf-8")
        print("wrote", OUT_DIR / filename)


if __name__ == "__main__":
    main()
