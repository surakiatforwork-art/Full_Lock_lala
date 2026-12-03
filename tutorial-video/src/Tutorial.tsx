import React from "react";
import {
  AbsoluteFill,
  CanvasImage,
  Sequence,
  interpolate,
  staticFile,
  useCurrentFrame,
  useVideoConfig,
} from "remotion";
import { Audio } from "@remotion/media";
import { loadFont } from "@remotion/fonts";
import timeline from "./timeline.json";
loadFont({
  family: "NotoThai",
  url: staticFile("fonts/NotoSansThai.ttf"),
  weight: "100 900",
});
type SceneData = (typeof timeline.scenes)[number];
const orange = "#ed4b15",
  purple = "#6f35b8",
  ink = "#232028";
const card: React.CSSProperties = {
  background: "#fff",
  border: "2px solid #eadfd7",
  borderRadius: 38,
  boxShadow: "0 18px 48px #33210e0d",
};
const Tag: React.FC<{ children: React.ReactNode }> = ({ children }) => (
  <div
    style={{
      display: "inline-flex",
      padding: "14px 25px",
      borderRadius: 50,
      background: "#fff0e8",
      color: orange,
      fontSize: 30,
      fontWeight: 750,
    }}
  >
    {children}
  </div>
);
const Screenshot: React.FC<{
  src: string;
  top?: number;
  height?: number;
  highlight?: [number, number, number, number];
}> = ({ src, top = 0, height = 970, highlight }) => {
  const f = useCurrentFrame();
  const { fps } = useVideoConfig();
  return (
    <div
      style={{
        position: "relative",
        width: 850,
        height,
        overflow: "hidden",
        ...card,
        scale: interpolate(f, [0, 0.6 * fps], [0.97, 1], {
          extrapolateRight: "clamp",
        }),
        opacity: interpolate(f, [0, 0.35 * fps], [0, 1], {
          extrapolateRight: "clamp",
        }),
      }}
    >
      <CanvasImage
        src={staticFile("screens/" + src)}
        style={{ position: "absolute", width: "100%", top }}
      />
      {highlight && (
        <div
          style={{
            position: "absolute",
            left: highlight[0],
            top: highlight[1],
            width: highlight[2],
            height: highlight[3],
            border: `5px solid ${orange}`,
            borderRadius: 24,
            boxShadow: "0 0 0 8px #ed4b1518",
          }}
        />
      )}
    </div>
  );
};
const CheckRow: React.FC<{ text: string; index: number }> = ({
  text,
  index,
}) => {
  const f = useCurrentFrame();
  const { fps } = useVideoConfig();
  return (
    <div
      style={{
        ...card,
        display: "flex",
        alignItems: "center",
        gap: 25,
        padding: "25px 30px",
        marginBottom: 19,
        opacity: interpolate(
          f,
          [index * 0.45 * fps, (index * 0.45 + 0.4) * fps],
          [0, 1],
          { extrapolateLeft: "clamp", extrapolateRight: "clamp" },
        ),
        translate: `${interpolate(f, [index * 0.45 * fps, (index * 0.45 + 0.4) * fps], [30, 0], { extrapolateLeft: "clamp", extrapolateRight: "clamp" })}px 0`,
      }}
    >
      <span style={{ color: "#219c60", fontSize: 45, fontWeight: 900 }}>✓</span>
      <span style={{ fontSize: 39, fontWeight: 650 }}>{text}</span>
    </div>
  );
};
const SwipeDemo: React.FC = () => {
  const f = useCurrentFrame();
  const { fps } = useVideoConfig();
  const progress = interpolate(f, [1.5 * fps, 3.5 * fps], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
  });
  const started = f > 4 * fps,
    confirm = f > 8 * fps;
  return (
    <div style={{ width: 850 }}>
      <div style={{ ...card, padding: 42, textAlign: "center" }}>
        <div style={{ fontSize: 90, color: orange }}>→</div>
        <div style={{ fontSize: 44, fontWeight: 800 }}>
          ปัดจนสุด แล้วปล่อยนิ้ว
        </div>
        <div style={{ fontSize: 32, color: "#7d7075", marginTop: 20 }}>
          เปิดเฉพาะงานที่ตรงเงื่อนไข
        </div>
      </div>
      <div style={{ ...card, padding: 35, marginTop: 35 }}>
        <div style={{ fontSize: 35, fontWeight: 750, marginBottom: 28 }}>
          {started ? "เปิดงานอัตโนมัติแล้ว" : "อ่านงานตลอด · คุณปัดรับงานเอง"}
        </div>
        <div
          style={{
            position: "relative",
            height: 140,
            borderRadius: 32,
            background: started ? "#fff" : orange,
            border: `4px solid ${orange}`,
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            color: started ? orange : "#fff",
            fontWeight: 800,
            fontSize: 40,
          }}
        >
          <span
            style={{
              marginLeft: !started ? 90 : 0,
              marginRight: confirm ? 130 : 0,
            }}
          >
            {confirm
              ? "ยืนยันเพื่อหยุด"
              : started
                ? "แตะเพื่อหยุด"
                : "ปัดเพื่อเริ่ม »"}
          </span>
          {!started && (
            <div
              style={{
                position: "absolute",
                top: 12,
                left: 12 + progress * 585,
                width: 112,
                height: 108,
                borderRadius: 24,
                background: "#fff",
                color: orange,
                display: "grid",
                placeItems: "center",
                fontSize: 62,
              }}
            >
              →
            </div>
          )}
          {confirm && (
            <div
              style={{
                position: "absolute",
                right: 10,
                top: 12,
                background: orange,
                color: "#fff",
                padding: "27px 18px",
                borderRadius: 22,
                fontSize: 30,
              }}
            >
              ยืนยัน
            </div>
          )}
        </div>
        <div style={{ marginTop: 24, fontSize: 28, color: "#877e79" }}>
          ภาพประกอบการปัดและแตะปุ่ม
        </div>
      </div>
      <div
        style={{
          textAlign: "center",
          marginTop: 36,
          color: started ? "#219c60" : orange,
          fontSize: 41,
          fontWeight: 800,
        }}
      >
        {started
          ? confirm
            ? "ยืนยันก่อนหยุดทำงาน"
            : "✓ ปล่อยนิ้วแล้วเริ่มทำงาน"
          : "ปัดไปทางขวาจนสุด →"}
      </div>
    </div>
  );
};
const Visual: React.FC<{ kind: string }> = ({ kind }) => {
  const f = useCurrentFrame();
  const { fps } = useVideoConfig();
  if (kind === "intro" || kind === "outro")
    return (
      <div style={{ textAlign: "center", width: 850 }}>
        <div
          style={{
            position: "relative",
            height: 540,
            display: "grid",
            placeItems: "center",
          }}
        >
          <div
            style={{
              position: "absolute",
              width: 500,
              height: 500,
              borderRadius: "50%",
              background: "#f4e6ff",
              scale: interpolate(f, [0, 2 * fps], [0.8, 1], {
                extrapolateRight: "clamp",
              }),
            }}
          />
          <CanvasImage
            src={staticFile("ghost.png")}
            style={{
              width: 690,
              position: "relative",
              translate: `0 ${Math.sin((f / fps) * 1.6) * 12}px`,
            }}
          />
        </div>
        <div
          style={{
            fontSize: 65,
            fontWeight: 900,
            letterSpacing: -2,
            marginTop: 25,
          }}
        >
          FULL LOCK
        </div>
        <div style={{ fontSize: 37, color: purple, marginTop: 12 }}>
          ตัวช่วยเลือกงานของคุณ
        </div>
        <div
          style={{
            display: "flex",
            justifyContent: "center",
            gap: 16,
            marginTop: 40,
          }}
        >
          <Tag>ตั้งค่าสิทธิ์</Tag>
          <Tag>เลือกเงื่อนไข</Tag>
          <Tag>ปัดเริ่ม</Tag>
        </div>
        {kind === "outro" && (
          <div style={{ marginTop: 35, fontSize: 31, color: "#70666c" }}>
            อ่านเฉพาะงานที่ส่งมาเป็นแจ้งเตือน
          </div>
        )}
      </div>
    );
  if (kind === "download")
    return (
      <div style={{ width: 850, ...card, overflow: "hidden" }}>
        <div
          style={{
            background: "#f2eeeb",
            padding: 25,
            fontSize: 29,
            color: "#5b5353",
            textAlign: "center",
          }}
        >
          https://lalamove-helper.vercel.app
        </div>
        <div style={{ padding: "55px 45px", textAlign: "center" }}>
          <CanvasImage
            src={staticFile("app-icon.png")}
            style={{ width: 220, borderRadius: 48 }}
          />
          <div style={{ fontSize: 65, fontWeight: 850, marginTop: 32 }}>
            Full Lock
          </div>
          <div style={{ fontSize: 37, marginTop: 18, color: "#72686b" }}>
            ช่วยกรองงานจากแจ้งเตือน
          </div>
          <div
            style={{
              padding: 28,
              background: orange,
              color: "#fff",
              borderRadius: 24,
              fontSize: 45,
              fontWeight: 800,
              marginTop: 48,
            }}
          >
            ดาวน์โหลดแอป ↓
          </div>
          <div style={{ fontSize: 30, color: "#716970", marginTop: 24 }}>
            สำหรับโทรศัพท์ Android
          </div>
        </div>
        <div
          style={{
            padding: 28,
            background: "#fff5ed",
            fontSize: 28,
            textAlign: "center",
          }}
        >
          ภาพประกอบ · เปิดไฟล์ APK ที่ดาวน์โหลดเพื่อติดตั้ง
        </div>
      </div>
    );
  if (kind === "permissions")
    return (
      <Screenshot
        src="permissions.png"
        height={1000}
        top={-80}
        highlight={[28, 640, 790, 240]}
      />
    );
  if (kind === "permission-list")
    return (
      <div style={{ width: 850 }}>
        {[
          "อ่านแจ้งเตือนงาน",
          "แสดงปุ่มลอย",
          "ข้อมูลการใช้งาน",
          "แจ้งเตือนจาก Full Lock",
          "ทำงานเบื้องหลัง",
        ].map((text, i) => (
          <CheckRow key={text} text={text} index={i} />
        ))}
        <div
          style={{
            textAlign: "center",
            fontSize: 36,
            color: purple,
            marginTop: 25,
            fontWeight: 750,
          }}
        >
          อนุญาต → กลับ Full Lock → ข้อถัดไป
        </div>
      </div>
    );
  if (kind === "profile")
    return (
      <div style={{ width: 850 }}>
        <Screenshot
          src="filters.png"
          height={380}
          top={-25}
          highlight={[655, 210, 150, 105]}
        />
        <div style={{ ...card, marginTop: 32, padding: 36 }}>
          <div style={{ fontSize: 40, fontWeight: 800, marginBottom: 25 }}>
            หนึ่งโปรไฟล์ = หนึ่งชุดเงื่อนไข
          </div>
          <CheckRow text="เลือกจากชื่อด้านบน" index={0} />
          <CheckRow text="เพิ่มใหม่ที่ปุ่ม จัดการ" index={1} />
          <CheckRow text="แก้แล้วบันทึกให้อัตโนมัติ" index={2} />
        </div>
      </div>
    );
  if (kind === "price")
    return (
      <div style={{ width: 850 }}>
        <Screenshot
          src="filters.png"
          top={-385}
          height={690}
          highlight={[32, 285, 780, 175]}
        />
        <div
          style={{
            ...card,
            padding: 30,
            marginTop: 30,
            fontSize: 36,
            fontWeight: 750,
            textAlign: "center",
          }}
        >
          รายได้สุทธิ = ราคา − ค่าธรรมเนียม + ทิป
          <div style={{ fontSize: 30, color: "#786d70", marginTop: 14 }}>
            ตัวอย่าง 83 − 16.60 + 7 = 73.40 บาท
          </div>
        </div>
      </div>
    );
  if (kind === "route")
    return (
      <div style={{ width: 850 }}>
        <Screenshot src="filters.png" top={-1060} height={500} />
        <div style={{ ...card, padding: 32, marginTop: 30, fontSize: 35 }}>
          <div style={{ fontWeight: 800, color: orange }}>
            ตัวอย่างชื่อพื้นที่หลายแห่ง
          </div>
          <div style={{ fontSize: 43, marginTop: 15 }}>
            บางพูด, คลองสาม, บางนา
          </div>
          <div style={{ marginTop: 22, color: "#776c70" }}>
            พื้นที่ที่ไม่อยากไป → เส้นทางที่ไม่ต้องการ
          </div>
        </div>
      </div>
    );
  if (kind === "types")
    return (
      <div style={{ width: 850, ...card, overflow: "hidden" }}>
        <div
          style={{
            background: orange,
            color: "#fff",
            padding: 28,
            fontWeight: 800,
            fontSize: 43,
          }}
        >
          ▣ ประเภทงาน
        </div>
        <div style={{ padding: 40 }}>
          <div style={{ fontSize: 32, color: "#8b7c7c", marginBottom: 25 }}>
            เลือกอย่างใดอย่างหนึ่ง
          </div>
          <div
            style={{
              fontSize: 45,
              fontWeight: 750,
              color: orange,
              marginBottom: 30,
            }}
          >
            ◉ ขนส่งสินค้า
          </div>
          <div style={{ fontSize: 45, fontWeight: 650 }}>
            ○ รับ-ส่งผู้โดยสาร
          </div>
          <div style={{ height: 2, background: "#eee4df", margin: "40px 0" }} />
          <div style={{ fontSize: 32, color: "#8b7c7c", marginBottom: 25 }}>
            เวลา · เลือกได้ทั้งสองแบบ
          </div>
          <CheckRow text="ขนส่งทันที" index={0} />
          <CheckRow text="งานล่วงหน้า" index={1} />
          <div style={{ fontSize: 27, color: "#827775", marginTop: 20 }}>
            ภาพประกอบตัวเลือกในหน้าตัวกรอง
          </div>
        </div>
      </div>
    );
  if (kind === "start") return <SwipeDemo />;
  if (kind === "floating")
    return (
      <div style={{ width: 850 }}>
        <Screenshot src="floating.png" height={800} top={-220} />
        <div
          style={{
            display: "flex",
            gap: 24,
            marginTop: 35,
            alignItems: "center",
          }}
        >
          <span style={{ fontSize: 105, color: "#219c60", fontWeight: 900 }}>
            ✓
          </span>
          <div style={{ fontSize: 43, fontWeight: 800 }}>
            ตรงเงื่อนไข
            <div style={{ fontSize: 32, fontWeight: 500, color: "#766970" }}>
              ราคาตัวหนา = รายได้สุทธิ
            </div>
          </div>
        </div>
      </div>
    );
  if (kind === "history")
    return (
      <div style={{ width: 850 }}>
        <Screenshot src="history.png" height={850} top={-100} />
        <div
          style={{
            marginTop: 30,
            ...card,
            padding: 28,
            fontSize: 41,
            fontWeight: 800,
            textAlign: "center",
            color: purple,
          }}
        >
          เปิดงานไม่ได้แล้ว
          <div style={{ fontSize: 30, fontWeight: 500, color: "#786b74" }}>
            เมื่อแจ้งเตือนหมดอายุหรือเปิดไม่ได้
          </div>
        </div>
      </div>
    );
  return (
    <div style={{ width: 850 }}>
      <div
        style={{
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
          gap: 24,
          marginBottom: 32,
        }}
      >
        <Tag>เว็บ → ดาวน์โหลด .flp</Tag>
        <span style={{ fontSize: 40 }}>→</span>
        <Tag>นำเข้าในแอป</Tag>
      </div>
      <Screenshot
        src="profiles.png"
        height={790}
        top={-70}
        highlight={[290, 405, 230, 100]}
      />
    </div>
  );
};
const Subtitles: React.FC<{ scene: SceneData }> = ({ scene }) => {
  const f = useCurrentFrame();
  const { fps } = useVideoConfig();
  const ms = (f / fps) * 1000;
  const caption = scene.captions.find((c) => ms >= c.startMs && ms < c.endMs);
  return (
    <div
      style={{
        position: "absolute",
        left: 80,
        right: 80,
        top: 1580,
        height: 200,
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
      }}
    >
      {caption && (
        <div
          style={{
            color: "#fff",
            background: ink,
            borderRadius: 27,
            padding: "23px 32px",
            fontSize: 45,
            lineHeight: 1.65,
            fontWeight: 650,
            textAlign: "center",
            boxShadow: "0 12px 30px #1d10251c",
            whiteSpace: "pre-wrap",
            maxWidth: "100%",
          }}
        >
          {caption.text}
        </div>
      )}
    </div>
  );
};
const Scene: React.FC<{ scene: SceneData; index: number }> = ({
  scene,
  index,
}) => {
  const f = useCurrentFrame();
  const { fps } = useVideoConfig();
  return (
    <AbsoluteFill
      style={{ fontFamily: "NotoThai", color: ink, background: "#fcf9f5" }}
    >
      <div
        style={{
          position: "absolute",
          width: 800,
          height: 800,
          borderRadius: "50%",
          background: "#f8e9dd",
          right: -420,
          top: -350,
        }}
      />
      <div
        style={{
          position: "absolute",
          left: 80,
          right: 80,
          top: 90,
          display: "flex",
          alignItems: "center",
          justifyContent: "space-between",
          fontSize: 27,
          color: "#82716a",
          fontWeight: 700,
        }}
      >
        <span>PHANToM</span>
        <span>คู่มือ Full Lock</span>
      </div>
      <div
        style={{
          position: "absolute",
          left: 80,
          top: 175,
          right: 80,
          opacity: interpolate(f, [0, 0.35 * fps], [0, 1], {
            extrapolateRight: "clamp",
          }),
          translate: `0 ${interpolate(f, [0, 0.5 * fps], [25, 0], { extrapolateRight: "clamp" })}px`,
        }}
      >
        <div
          style={{
            fontSize: 29,
            fontWeight: 800,
            color: orange,
            marginBottom: 22,
          }}
        >
          {scene.eyebrow}
        </div>
        <div
          style={{
            fontSize: 85,
            lineHeight: 1.2,
            fontWeight: 850,
            letterSpacing: -2,
            whiteSpace: "pre-line",
          }}
        >
          {scene.title}
        </div>
      </div>
      <div
        style={{
          position: "absolute",
          left: 0,
          right: 0,
          top: 520,
          height: 1000,
          display: "flex",
          justifyContent: "center",
          alignItems: "center",
          opacity: interpolate(
            f,
            [0, 0.35 * fps, scene.duration - 0.25 * fps, scene.duration],
            [0, 1, 1, 0],
            { extrapolateRight: "clamp" },
          ),
        }}
      >
        <Visual kind={scene.visual} />
      </div>
      <Subtitles scene={scene} />
      <div
        style={{
          position: "absolute",
          left: 80,
          right: 80,
          bottom: 90,
          fontSize: 27,
          color: "#8a7974",
          display: "flex",
          justifyContent: "space-between",
          gap: 30,
          alignItems: "end",
        }}
      >
        <span style={{ maxWidth: 760, lineHeight: 1.5 }}>{scene.note}</span>
        <span style={{ fontWeight: 800, color: orange, whiteSpace: "nowrap" }}>
          {String(index + 1).padStart(2, "0")} / 13
        </span>
      </div>
      <div
        style={{
          position: "absolute",
          left: 0,
          bottom: 0,
          height: 8,
          background: orange,
          width: interpolate(
            scene.start + f,
            [0, timeline.duration],
            [0, 1080],
          ),
        }}
      />
      {scene.clips.map((clip) => (
        <Sequence
          key={clip.src}
          name={"พากย์ " + clip.src}
          from={clip.fromFrame}
          durationInFrames={clip.frames}
        >
          <Audio src={staticFile(clip.src)} />
        </Sequence>
      ))}
    </AbsoluteFill>
  );
};
export const Tutorial: React.FC = () => (
  <AbsoluteFill>
    <Sequence
      name="เปิดคลิป"
      from={timeline.scenes[0].start}
      durationInFrames={timeline.scenes[0].duration}
    >
      <Scene scene={timeline.scenes[0]} index={0} />
    </Sequence>
    <Sequence
      name="ดาวน์โหลด"
      from={timeline.scenes[1].start}
      durationInFrames={timeline.scenes[1].duration}
    >
      <Scene scene={timeline.scenes[1]} index={1} />
    </Sequence>
    <Sequence
      name="สิทธิ์ครั้งแรก"
      from={timeline.scenes[2].start}
      durationInFrames={timeline.scenes[2].duration}
    >
      <Scene scene={timeline.scenes[2]} index={2} />
    </Sequence>
    <Sequence
      name="สิทธิ์ทั้งห้าข้อ"
      from={timeline.scenes[3].start}
      durationInFrames={timeline.scenes[3].duration}
    >
      <Scene scene={timeline.scenes[3]} index={3} />
    </Sequence>
    <Sequence
      name="เลือกโปรไฟล์"
      from={timeline.scenes[4].start}
      durationInFrames={timeline.scenes[4].duration}
    >
      <Scene scene={timeline.scenes[4]} index={4} />
    </Sequence>
    <Sequence
      name="ช่วงราคา"
      from={timeline.scenes[5].start}
      durationInFrames={timeline.scenes[5].duration}
    >
      <Scene scene={timeline.scenes[5]} index={5} />
    </Sequence>
    <Sequence
      name="เลือกเส้นทาง"
      from={timeline.scenes[6].start}
      durationInFrames={timeline.scenes[6].duration}
    >
      <Scene scene={timeline.scenes[6]} index={6} />
    </Sequence>
    <Sequence
      name="ประเภทงาน"
      from={timeline.scenes[7].start}
      durationInFrames={timeline.scenes[7].duration}
    >
      <Scene scene={timeline.scenes[7]} index={7} />
    </Sequence>
    <Sequence
      name="เริ่มและหยุด"
      from={timeline.scenes[8].start}
      durationInFrames={timeline.scenes[8].duration}
    >
      <Scene scene={timeline.scenes[8]} index={8} />
    </Sequence>
    <Sequence
      name="ปุ่มลอย"
      from={timeline.scenes[9].start}
      durationInFrames={timeline.scenes[9].duration}
    >
      <Scene scene={timeline.scenes[9]} index={9} />
    </Sequence>
    <Sequence
      name="ประวัติงาน"
      from={timeline.scenes[10].start}
      durationInFrames={timeline.scenes[10].duration}
    >
      <Scene scene={timeline.scenes[10]} index={10} />
    </Sequence>
    <Sequence
      name="นำเข้าโปรไฟล์"
      from={timeline.scenes[11].start}
      durationInFrames={timeline.scenes[11].duration}
    >
      <Scene scene={timeline.scenes[11]} index={11} />
    </Sequence>
    <Sequence
      name="พร้อมใช้งาน"
      from={timeline.scenes[12].start}
      durationInFrames={timeline.scenes[12].duration}
    >
      <Scene scene={timeline.scenes[12]} index={12} />
    </Sequence>
  </AbsoluteFill>
);
